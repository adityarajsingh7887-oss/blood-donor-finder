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
 * Handles POST /request-status to toggle a blood request between PENDING and FULFILLED.
 */
@WebServlet("/request-status")
public class UpdateRequestStatusServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("id");
        String status = request.getParameter("status");
        String redirectBase = request.getContextPath() + "/requests";

        if (idParam == null || status == null) {
            response.sendRedirect(redirectBase + "?error=Missing+request+ID+or+status.");
            return;
        }

        String normalizedStatus = status.trim().toUpperCase();
        if (!"FULFILLED".equals(normalizedStatus) && !"PENDING".equals(normalizedStatus)) {
            response.sendRedirect(redirectBase + "?error=Invalid+status+value.");
            return;
        }

        int requestId;
        try {
            requestId = Integer.parseInt(idParam.trim());
        } catch (NumberFormatException e) {
            response.sendRedirect(redirectBase + "?error=Invalid+request+ID.");
            return;
        }

        String sql = "UPDATE blood_requests SET status = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, normalizedStatus);
            ps.setInt(2, requestId);
            int updated = ps.executeUpdate();

            if (updated > 0) {
                response.sendRedirect(redirectBase + "?updated=1");
            } else {
                response.sendRedirect(redirectBase + "?error=Blood+request+not+found.");
            }

        } catch (SQLException e) {
            getServletContext().log("Database error in UpdateRequestStatusServlet", e);
            response.sendRedirect(redirectBase + "?error=Database+error+updating+status.");
        }
    }
}
