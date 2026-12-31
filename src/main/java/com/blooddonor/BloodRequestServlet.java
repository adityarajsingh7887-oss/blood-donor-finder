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
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller servlet for /requests.
 * GET fetches all emergency blood requests and forwards to requests.jsp.
 * POST inserts a new emergency blood request into MySQL.
 */
@WebServlet("/requests")
public class BloodRequestServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<BloodRequest> requestList = new ArrayList<>();
        int pendingCount = 0;
        int fulfilledCount = 0;

        String sql = "SELECT id, patient_name, blood_group, hospital, city, "
                   + "contact_phone, status, donor_id FROM blood_requests ORDER BY id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int rawDonorId = rs.getInt("donor_id");
                Integer donorId = rs.wasNull() ? null : rawDonorId;
                String status = rs.getString("status");

                BloodRequest br = new BloodRequest(
                        rs.getInt("id"),
                        rs.getString("patient_name"),
                        rs.getString("blood_group"),
                        rs.getString("hospital"),
                        rs.getString("city"),
                        rs.getString("contact_phone"),
                        status,
                        donorId
                );
                requestList.add(br);

                if ("FULFILLED".equalsIgnoreCase(status)) {
                    fulfilledCount++;
                } else {
                    pendingCount++;
                }
            }

        } catch (SQLException e) {
            getServletContext().log("Database error in BloodRequestServlet (GET)", e);
            request.setAttribute("dbError",
                    "Unable to load blood requests right now. Please check your MySQL connection and schema.");
        }

        request.setAttribute("requestList", requestList);
        request.setAttribute("pendingCount", pendingCount);
        request.setAttribute("fulfilledCount", fulfilledCount);

        request.getRequestDispatcher("requests.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String patientName = trimOrEmpty(request.getParameter("patient_name"));
        String bloodGroup = trimOrEmpty(request.getParameter("blood_group"));
        String hospital = trimOrEmpty(request.getParameter("hospital"));
        String city = trimOrEmpty(request.getParameter("city"));
        String contactPhone = trimOrEmpty(request.getParameter("contact_phone"));

        String baseUrl = request.getContextPath() + "/requests";

        if (patientName.isEmpty() || bloodGroup.isEmpty() || hospital.isEmpty()
                || city.isEmpty() || contactPhone.isEmpty()) {
            redirectWithError(response, baseUrl, "All blood request fields are required.");
            return;
        }

        if (!contactPhone.matches("\\d{10}")) {
            redirectWithError(response, baseUrl, "Contact phone must be a valid 10-digit number.");
            return;
        }

        String sql = "INSERT INTO blood_requests "
                   + "(patient_name, blood_group, hospital, city, contact_phone) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, patientName);
            ps.setString(2, bloodGroup);
            ps.setString(3, hospital);
            ps.setString(4, city);
            ps.setString(5, contactPhone);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                response.sendRedirect(baseUrl + "?created=1");
            } else {
                redirectWithError(response, baseUrl, "Could not create the blood request.");
            }

        } catch (SQLException e) {
            getServletContext().log("Database error in BloodRequestServlet (POST)", e);
            redirectWithError(response, baseUrl, "Database error while posting the blood request.");
        }
    }

    private void redirectWithError(HttpServletResponse response, String baseUrl, String message)
            throws IOException {
        String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8);
        response.sendRedirect(baseUrl + "?error=" + encoded);
    }

    private String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
