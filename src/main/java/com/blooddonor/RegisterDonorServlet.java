package com.blooddonor;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Controller servlet for POST /register.
 * Validates donor details (including age 18-65 and 10-digit phone),
 * handles duplicate phone errors gracefully, and redirects with a status message.
 */
@WebServlet("/register")
public class RegisterDonorServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String name = trimOrEmpty(request.getParameter("name"));
        String bloodGroup = trimOrEmpty(request.getParameter("blood_group"));
        String ageParam = trimOrEmpty(request.getParameter("age"));
        String city = trimOrEmpty(request.getParameter("city"));
        String phone = trimOrEmpty(request.getParameter("phone"));
        boolean isAvailable = request.getParameter("is_available") != null;

        // Basic required checks
        if (name.isEmpty() || bloodGroup.isEmpty() || ageParam.isEmpty()
                || city.isEmpty() || phone.isEmpty()) {
            redirectWithError(request, response, "All required fields must be filled out.");
            return;
        }

        if (name.length() > 100 || bloodGroup.length() > 5 || city.length() > 50) {
            redirectWithError(request, response, "One or more fields exceed the maximum allowed length.");
            return;
        }

        // Validate age (18 to 65)
        int age;
        try {
            age = Integer.parseInt(ageParam);
        } catch (NumberFormatException e) {
            redirectWithError(request, response, "Age must be a valid number.");
            return;
        }
        if (age < 18 || age > 65) {
            redirectWithError(request, response, "Donor age must be between 18 and 65 years.");
            return;
        }

        // Validate 10-digit phone number
        if (!phone.matches("\\d{10}")) {
            redirectWithError(request, response, "Please enter a valid 10-digit phone number (digits only).");
            return;
        }

        String sql = "INSERT INTO donors (name, blood_group, age, city, phone, is_available) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, bloodGroup);
            ps.setInt(3, age);
            ps.setString(4, city);
            ps.setString(5, phone);
            ps.setBoolean(6, isAvailable);

            int rowsInserted = ps.executeUpdate();
            if (rowsInserted > 0) {
                response.sendRedirect(request.getContextPath() + "/all?registered=1");
            } else {
                redirectWithError(request, response, "Could not save donor details. Please try again.");
            }

        } catch (SQLException e) {
            // MySQL duplicate entry error code is 1062 (SQLState 23000)
            if (e.getErrorCode() == 1062 || "23000".equals(e.getSQLState())) {
                redirectWithError(request, response,
                        "A donor with phone number " + phone + " is already registered.");
            } else {
                getServletContext().log("Database error in RegisterDonorServlet", e);
                redirectWithError(request, response,
                        "Database error while saving donor details. Please check your MySQL connection.");
            }
        }
    }

    private void redirectWithError(HttpServletRequest request, HttpServletResponse response, String message)
            throws IOException {
        String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8);
        response.sendRedirect(request.getContextPath() + "/register.html?error=" + encoded);
    }

    private String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
