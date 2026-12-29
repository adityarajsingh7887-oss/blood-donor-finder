package com.blooddonor;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Handles POST requests from register.html to save a new blood donor into MySQL.
 */
@WebServlet("/register")
public class RegisterDonorServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");

        String name = trimOrEmpty(request.getParameter("name"));
        String bloodGroup = trimOrEmpty(request.getParameter("blood_group"));
        String city = trimOrEmpty(request.getParameter("city"));
        String phone = trimOrEmpty(request.getParameter("phone"));

        try (PrintWriter out = response.getWriter()) {

            // Server-side validation
            if (name.isEmpty() || bloodGroup.isEmpty() || city.isEmpty() || phone.isEmpty()) {
                renderMessage(out, false, "Registration Failed",
                        "All fields are required. Please complete the form and try again.",
                        null, null, null, null);
                return;
            }

            if (name.length() > 100 || bloodGroup.length() > 5 || city.length() > 50) {
                renderMessage(out, false, "Registration Failed",
                        "One or more fields exceed the maximum allowed length.",
                        null, null, null, null);
                return;
            }

            if (!phone.matches("\\d{10}")) {
                renderMessage(out, false, "Invalid Phone Number",
                        "Please enter a valid 10-digit phone number (digits only).",
                        null, null, null, null);
                return;
            }

            String sql = "INSERT INTO donors (name, blood_group, city, phone) VALUES (?, ?, ?, ?)";

            // try-with-resources automatically closes Connection and PreparedStatement
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, bloodGroup);
                ps.setString(3, city);
                ps.setString(4, phone);

                int rowsInserted = ps.executeUpdate();

                if (rowsInserted > 0) {
                    renderMessage(out, true, "Donor Registered Successfully",
                            "Thank you for registering! Your profile is now live in the directory.",
                            name, bloodGroup, city, phone);
                } else {
                    renderMessage(out, false, "Registration Failed",
                            "Could not save your details. Please try again.",
                            null, null, null, null);
                }

            } catch (SQLException e) {
                getServletContext().log("Database error in RegisterDonorServlet", e);
                renderMessage(out, false, "Database Error",
                        "Unable to save donor details right now. Please check your MySQL connection and try again.",
                        null, null, null, null);
            }
        }
    }

    /**
     * Writes a modern HTML status page with the sticky navbar and action buttons.
     */
    private void renderMessage(PrintWriter out, boolean success, String heading, String message,
                               String name, String bloodGroup, String city, String phone) {
        String statusClass = success ? "alert-success" : "alert-error";

        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"en\">");
        out.println("<head>");
        out.println("    <meta charset=\"UTF-8\">");
        out.println("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        out.println("    <title>" + escapeHtml(heading) + " - Blood Donor Finder</title>");
        out.println("    <link rel=\"stylesheet\" href=\"style.css\">");
        out.println("</head>");
        out.println("<body>");
        out.println("    <nav class=\"navbar\">");
        out.println("        <div class=\"nav-inner\">");
        out.println("            <a href=\"index.html\" class=\"nav-brand\">");
        out.println("                <span class=\"nav-logo\" aria-hidden=\"true\">");
        out.println("                    <svg width=\"20\" height=\"20\" viewBox=\"0 0 24 24\" fill=\"currentColor\">");
        out.println("                        <path d=\"M12 2.69l5.66 5.66a8 8 0 1 1-11.31 0z\"/>");
        out.println("                    </svg>");
        out.println("                </span>");
        out.println("                <span class=\"nav-brand-text\">Blood<span>Finder</span></span>");
        out.println("            </a>");
        out.println("            <div class=\"nav-links\">");
        out.println("                <a href=\"index.html\" class=\"nav-link\">Find Donors</a>");
        out.println("                <a href=\"register.html\" class=\"nav-link active\">Register Donor</a>");
        out.println("                <a href=\"all\" class=\"nav-link\">View All Donors</a>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("    </nav>");

        out.println("    <main class=\"page-main\">");
        out.println("        <section class=\"card card-centered\">");
        out.println("            <div class=\"alert " + statusClass + "\">");
        out.println("                <h2>" + escapeHtml(heading) + "</h2>");
        out.println("                <p>" + escapeHtml(message) + "</p>");
        out.println("            </div>");

        if (success && name != null) {
            out.println("            <div class=\"summary-box\">");
            out.println("                <p><strong>Name:</strong> " + escapeHtml(name) + "</p>");
            out.println("                <p><strong>Blood Group:</strong> <span class=\"" + getBadgeClass(bloodGroup) + "\">" + escapeHtml(bloodGroup) + "</span></p>");
            out.println("                <p><strong>City:</strong> " + escapeHtml(city) + "</p>");
            out.println("                <p><strong>Phone:</strong> " + escapeHtml(phone) + "</p>");
            out.println("            </div>");
        }

        out.println("            <div class=\"btn-group\">");
        out.println("                <a href=\"all\" class=\"btn btn-primary\">View All Donors</a>");
        out.println("                <a href=\"index.html\" class=\"btn btn-secondary\">Find Donors</a>");
        out.println("                <a href=\"register.html\" class=\"btn btn-secondary\">Register Another</a>");
        out.println("            </div>");
        out.println("        </section>");
        out.println("    </main>");

        out.println("    <footer class=\"site-footer\">");
        out.println("        <p>Blood Donor Finder Directory &bull; Built with Jakarta Servlets, JDBC &amp; MySQL</p>");
        out.println("    </footer>");
        out.println("</body>");
        out.println("</html>");
    }

    private String getBadgeClass(String bloodGroup) {
        if (bloodGroup == null) return "blood-badge";
        if (bloodGroup.startsWith("AB")) return "blood-badge badge-ab";
        if (bloodGroup.startsWith("A")) return "blood-badge badge-a";
        if (bloodGroup.startsWith("B")) return "blood-badge badge-b";
        if (bloodGroup.startsWith("O")) return "blood-badge badge-o";
        return "blood-badge";
    }

    private String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}
