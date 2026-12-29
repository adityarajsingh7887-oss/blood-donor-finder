package com.blooddonor;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Handles requests to /delete.
 * Deletes a donor record by ID using PreparedStatement and redirects back to /all.
 */
@WebServlet("/delete")
public class DeleteDonorServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        deleteDonor(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Redirect back safely if someone visits /delete directly in the address bar
        response.sendRedirect(request.getContextPath() + "/all");
    }

    private void deleteDonor(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String idParam = request.getParameter("id");
        String redirectBase = request.getContextPath() + "/all";

        if (idParam == null || idParam.trim().isEmpty()) {
            response.sendRedirect(redirectBase + "?error=1");
            return;
        }

        int donorId;
        try {
            donorId = Integer.parseInt(idParam.trim());
        } catch (NumberFormatException e) {
            response.sendRedirect(redirectBase + "?error=1");
            return;
        }

        String sql = "DELETE FROM donors WHERE id = ?";

        // try-with-resources automatically closes Connection and PreparedStatement
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, donorId);
            int rowsDeleted = ps.executeUpdate();

            if (rowsDeleted > 0) {
                response.sendRedirect(redirectBase + "?deleted=1");
            } else {
                response.sendRedirect(redirectBase + "?error=1");
            }

        } catch (SQLException e) {
            getServletContext().log("Database error in DeleteDonorServlet", e);
            response.sendRedirect(redirectBase + "?error=1");
        }
    }
}
