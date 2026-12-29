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
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Handles GET requests from index.html to search donors by blood group
 * and optional city. Shows a compatibility tip banner and Call button.
 */
@WebServlet("/search")
public class SearchDonorServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html; charset=UTF-8");

        String bloodGroup = trimOrEmpty(request.getParameter("blood_group"));
        String city = trimOrEmpty(request.getParameter("city"));

        try (PrintWriter out = response.getWriter()) {

            printPageTop(out, "Search Results - Blood Donor Finder");

            out.println("    <header class=\"hero hero-compact\">");
            out.println("        <div class=\"hero-content\">");
            out.println("            <span class=\"hero-eyebrow\">Search Results</span>");
            out.println("            <h1>Matching Blood Donors</h1>");
            if (!bloodGroup.isEmpty() && !city.isEmpty()) {
                out.println("            <p>Showing " + escapeHtml(bloodGroup) + " donors in cities matching \""
                        + escapeHtml(city) + "\".</p>");
            } else if (!bloodGroup.isEmpty()) {
                out.println("            <p>Showing " + escapeHtml(bloodGroup) + " donors across all cities.</p>");
            } else {
                out.println("            <p>Select a blood group to view matching donors.</p>");
            }
            out.println("        </div>");
            out.println("    </header>");

            out.println("    <main class=\"page-main overlap-top\">");
            out.println("        <section class=\"card\">");

            // Require a blood group selection before querying
            if (bloodGroup.isEmpty()) {
                out.println("            <div class=\"alert alert-error\">");
                out.println("                <h2>Blood Group Required</h2>");
                out.println("                <p>Please select a blood group on the Find Donors page to search.</p>");
                out.println("            </div>");
                renderFooterLinks(out);
                return;
            }

            // Compatibility Tip banner
            String compatTip = getCompatibilityTip(bloodGroup);
            if (!compatTip.isEmpty()) {
                out.println("            <div class=\"compat-banner\">");
                out.println("                <span class=\"compat-icon\" aria-hidden=\"true\">");
                out.println(
                        "                    <svg width=\"18\" height=\"18\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2.2\" stroke-linecap=\"round\" stroke-linejoin=\"round\">");
                out.println("                        <circle cx=\"12\" cy=\"12\" r=\"10\"></circle>");
                out.println("                        <line x1=\"12\" y1=\"16\" x2=\"12\" y2=\"12\"></line>");
                out.println("                        <line x1=\"12\" y1=\"8\" x2=\"12.01\" y2=\"8\"></line>");
                out.println("                    </svg>");
                out.println("                </span>");
                out.println(
                        "                <div><strong>Compatibility Tip:</strong> " + escapeHtml(compatTip) + "</div>");
                out.println("            </div>");
            }

            boolean filterByCity = !city.isEmpty();

            String sql = filterByCity
                    ? "SELECT id, name, blood_group, city, phone FROM donors "
                            + "WHERE blood_group = ? AND LOWER(city) LIKE LOWER(?) ORDER BY id DESC"
                    : "SELECT id, name, blood_group, city, phone FROM donors "
                            + "WHERE blood_group = ? ORDER BY id ASC";

            out.println("            <div class=\"table-toolbar\">");
            out.println("                <h2>Results for <span class=\"" + getBadgeClass(bloodGroup) + "\">"
                    + escapeHtml(bloodGroup) + "</span></h2>");
            out.println("                <a href=\"index.html\" class=\"btn btn-secondary\">Modify Search</a>");
            out.println("            </div>");

            // try-with-resources automatically closes Connection, PreparedStatement, and
            // ResultSet
            try (Connection conn = DBConnection.getConnection();
                    PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, bloodGroup);
                if (filterByCity) {
                    ps.setString(2, "%" + city + "%");
                }

                try (ResultSet rs = ps.executeQuery()) {
                    int count = 0;

                    out.println("            <div class=\"table-wrapper\">");
                    out.println("                <table class=\"donor-table\">");
                    out.println("                    <thead>");
                    out.println("                        <tr>");
                    out.println("                            <th>ID</th>");
                    out.println("                            <th>Name</th>");
                    out.println("                            <th>Blood Group</th>");
                    out.println("                            <th>City</th>");
                    out.println("                            <th>Phone</th>");
                    out.println("                            <th>Contact</th>");
                    out.println("                        </tr>");
                    out.println("                    </thead>");
                    out.println("                    <tbody>");

                    while (rs.next()) {
                        count++;
                        String phone = rs.getString("phone");
                        String group = rs.getString("blood_group");

                        out.println("                        <tr>");
                        out.println("                            <td>#" + rs.getInt("id") + "</td>");
                        out.println("                            <td class=\"donor-name\">"
                                + escapeHtml(rs.getString("name")) + "</td>");
                        out.println("                            <td><span class=\"" + getBadgeClass(group) + "\">"
                                + escapeHtml(group) + "</span></td>");
                        out.println("                            <td>" + escapeHtml(rs.getString("city")) + "</td>");
                        out.println("                            <td>" + escapeHtml(phone) + "</td>");
                        out.println("                            <td><a href=\"tel:" + cleanPhoneForTel(phone)
                                + "\" class=\"btn-call\">&#9742; Call</a></td>");
                        out.println("                        </tr>");
                    }

                    out.println("                    </tbody>");
                    out.println("                </table>");
                    out.println("            </div>");

                    if (count == 0) {
                        out.println("            <div class=\"empty-state\">");
                        out.println("                <p>No donors found matching your search criteria.</p>");
                        out.println(
                                "                <p>Try searching without a city filter or check compatible blood groups above.</p>");
                        out.println("            </div>");
                    } else {
                        String label = count == 1 ? "donor" : "donors";
                        out.println("            <p class=\"result-count\">Found <strong>" + count
                                + "</strong> matching " + label + ".</p>");
                    }
                }

            } catch (SQLException e) {
                getServletContext().log("Database error in SearchDonorServlet", e);
                out.println("            <div class=\"alert alert-error\">");
                out.println("                <h2>Database Error</h2>");
                out.println(
                        "                <p>Unable to search donors right now. Please check your MySQL connection and try again.</p>");
                out.println("            </div>");
            }

            renderFooterLinks(out);
        }
    }

    /**
     * Returns a short red-blood-cell compatibility tip for the searched group.
     */
    private String getCompatibilityTip(String bloodGroup) {
        return switch (bloodGroup) {
            case "O-" -> "O- patients can receive from: O- only. (O- is the universal red cell donor!)";
            case "O+" -> "O+ patients can receive from: O+, O-.";
            case "A-" -> "A- patients can receive from: A-, O-.";
            case "A+" -> "A+ patients can receive from: A+, A-, O+, O-.";
            case "B-" -> "B- patients can receive from: B-, O-.";
            case "B+" -> "B+ patients can receive from: B+, B-, O+, O-.";
            case "AB-" -> "AB- patients can receive from: AB-, A-, B-, O-.";
            case "AB+" -> "AB+ patients can receive from: AB+, AB-, A+, A-, B+, B-, O+, O-. (Universal recipient!)";
            default -> "";
        };
    }

    private void printPageTop(PrintWriter out, String title) {
        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"en\">");
        out.println("<head>");
        out.println("    <meta charset=\"UTF-8\">");
        out.println("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        out.println("    <title>" + escapeHtml(title) + "</title>");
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
        out.println("                <a href=\"index.html\" class=\"nav-link active\">Find Donors</a>");
        out.println("                <a href=\"register.html\" class=\"nav-link\">Register Donor</a>");
        out.println("                <a href=\"all\" class=\"nav-link\">View All Donors</a>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("    </nav>");
    }

    private void renderFooterLinks(PrintWriter out) {
        out.println("            <div class=\"btn-group\">");
        out.println("                <a href=\"index.html\" class=\"btn btn-primary\">New Search</a>");
        out.println("                <a href=\"all\" class=\"btn btn-secondary\">View All Donors</a>");
        out.println("                <a href=\"register.html\" class=\"btn btn-secondary\">Register as Donor</a>");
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
        if (bloodGroup == null)
            return "blood-badge";
        if (bloodGroup.startsWith("AB"))
            return "blood-badge badge-ab";
        if (bloodGroup.startsWith("A"))
            return "blood-badge badge-a";
        if (bloodGroup.startsWith("B"))
            return "blood-badge badge-b";
        if (bloodGroup.startsWith("O"))
            return "blood-badge badge-o";
        return "blood-badge";
    }

    private String cleanPhoneForTel(String phone) {
        return phone == null ? "" : phone.replaceAll("[^0-9+]", "");
    }

    private String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private String escapeHtml(String value) {
        if (value == null)
            return "";
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
