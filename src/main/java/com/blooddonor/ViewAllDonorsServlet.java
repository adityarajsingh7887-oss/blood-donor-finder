package com.blooddonor;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Controller servlet for GET /all.
 * Fetches all donors from MySQL, computes summary stats, and forwards to donors.jsp.
 */
@WebServlet("/all")
public class ViewAllDonorsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Donor> donorList = new ArrayList<>();
        Set<String> cities = new HashSet<>();
        int availableCount = 0;

        String sql = "SELECT id, name, blood_group, age, city, phone, is_available "
                   + "FROM donors ORDER BY id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Donor donor = new Donor(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("blood_group"),
                        rs.getInt("age"),
                        rs.getString("city"),
                        rs.getString("phone"),
                        rs.getBoolean("is_available")
                );
                donorList.add(donor);

                if (donor.isAvailable()) {
                    availableCount++;
                }
                if (donor.getCity() != null && !donor.getCity().trim().isEmpty()) {
                    cities.add(donor.getCity().trim().toLowerCase());
                }
            }

        } catch (SQLException e) {
            getServletContext().log("Database error in ViewAllDonorsServlet", e);
            request.setAttribute("dbError",
                    "Unable to load donors right now. Please verify your MySQL connection and schema.");
        }

        // Pass model data and counts to the JSP view
        request.setAttribute("donorList", donorList);
        request.setAttribute("totalCount", donorList.size());
        request.setAttribute("availableCount", availableCount);
        request.setAttribute("distinctCities", cities.size());

        request.getRequestDispatcher("donors.jsp").forward(request, response);
    }
}
