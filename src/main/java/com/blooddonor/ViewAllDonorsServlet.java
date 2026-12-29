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
 * Handles GET requests to /all.
 * Displays summary statistics (Total Donors, Distinct Cities) and a table
 * of all registered donors with Call and Delete actions.
 */
@WebServlet("/all")
public class ViewAllDonorsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html; charset=UTF-8");

        String deletedFlag = request.getParameter("deleted");
        String errorFlag = request.getParameter("error");

        try (PrintWriter out = response.getWriter()) {

            printPageTop(out, "All Donors - Blood Donor Finder");

            out.println("    <header class=\"hero hero-compact\">");
            out.println("        <div class=\"hero-content\">");
            out.println("            <span class=\"hero-eyebrow\">Complete Directory</span>");
            out.println("            <h1>All Registered Donors</h1>");
            out.println(
                    "            <p>View live directory stats, contact donors directly, or remove outdated entries.</p>");
            out.println("        </div>");
            out.println("    </header>");

            out.println("    <main class=\"page-main overlap-top\">");

            String statsSql = "SELECT COUNT(*) AS total_donors, "
                    + "COUNT(DISTINCT LOWER(TRIM(city))) AS total_cities FROM donors";
            String listSql = "SELECT id, name, blood_group, city, phone FROM donors ORDER BY id ASC";

            try (Connection conn = DBConnection.getConnection()) {

                // 1. Fetch summary counts
                int totalDonors = 0;
                int totalCities = 0;
                try (PreparedStatement statsPs = conn.prepareStatement(statsSql);
                        ResultSet statsRs = statsPs.executeQuery()) {
                    if (statsRs.next()) {
                        totalDonors = statsRs.getInt("total_donors");
                        totalCities = statsRs.getInt("total_cities");
                    }
                }

                // Summary stat cards
                out.println("        <section class=\"stats-grid\">");
                out.println("            <div class=\"stat-card\">");
                out.println("                <div class=\"stat-icon\" aria-hidden=\"true\">");
                out.println(
                        "                    <svg width=\"24\" height=\"24\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\" stroke-linecap=\"round\" stroke-linejoin=\"round\">");
                out.println("                        <path d=\"M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2\"></path>");
                out.println("                        <circle cx=\"9\" cy=\"7\" r=\"4\"></circle>");
                out.println("                        <path d=\"M23 21v-2a4 4 0 0 0-3-3.87\"></path>");
                out.println("                        <path d=\"M16 3.13a4 4 0 0 1 0 7.75\"></path>");
                out.println("                    </svg>");
                out.println("                </div>");
                out.println("                <div>");
                out.println("                    <div class=\"stat-value\">" + totalDonors + "</div>");
                out.println("                    <div class=\"stat-label\">Total Registered Donors</div>");
                out.println("                </div>");
                out.println("            </div>");

                out.println("            <div class=\"stat-card\">");
                out.println("                <div class=\"stat-icon stat-icon-blue\" aria-hidden=\"true\">");
                out.println(
                        "                    <svg width=\"24\" height=\"24\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\" stroke-linecap=\"round\" stroke-linejoin=\"round\">");
                out.println(
                        "                        <path d=\"M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z\"></path>");
                out.println("                        <circle cx=\"12\" cy=\"10\" r=\"3\"></circle>");
                out.println("                    </svg>");
                out.println("                </div>");
                out.println("                <div>");
                out.println("                    <div class=\"stat-value\">" + totalCities + "</div>");
                out.println("                    <div class=\"stat-label\">Distinct Cities Covered</div>");
                out.println("                </div>");
                out.println("            </div>");
                out.println("        </section>");

                // Directory table card
                out.println("        <section class=\"card\">");

                if ("1".equals(deletedFlag)) {
                    out.println("            <div class=\"alert alert-success\">");
                    out.println("                <p>Donor record deleted successfully.</p>");
                    out.println("            </div>");
                } else if ("1".equals(errorFlag)) {
                    out.println("            <div class=\"alert alert-error\">");
                    out.println("                <p>Could not delete the donor record. Please try again.</p>");
                    out.println("            </div>");
                }

                out.println("            <div class=\"table-toolbar\">");
                out.println("                <h2>Donor Directory</h2>");
                out.println("                <a href=\"register.html\" class=\"btn btn-primary\">+ Register Donor</a>");
                out.println("            </div>");

                // 2. Fetch and render all donors
                try (PreparedStatement listPs = conn.prepareStatement(listSql);
                        ResultSet rs = listPs.executeQuery()) {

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
                    out.println("                            <th>Actions</th>");
                    out.println("                        </tr>");
                    out.println("                    </thead>");
                    out.println("                    <tbody>");

                    while (rs.next()) {
                        count++;
                        int id = rs.getInt("id");
                        String name = rs.getString("name");
                        String bloodGroup = rs.getString("blood_group");
                        String city = rs.getString("city");
                        String phone = rs.getString("phone");

                        out.println("                        <tr>");
                        out.println("                            <td>#" + id + "</td>");
                        out.println(
                                "                            <td class=\"donor-name\">" + escapeHtml(name) + "</td>");
                        out.println("                            <td><span class=\"" + getBadgeClass(bloodGroup) + "\">"
                                + escapeHtml(bloodGroup) + "</span></td>");
                        out.println("                            <td>" + escapeHtml(city) + "</td>");
                        out.println("                            <td>" + escapeHtml(phone) + "</td>");
                        out.println("                            <td>");
                        out.println("                                <div class=\"actions-cell\">");
                        out.println("                                    <a href=\"tel:" + cleanPhoneForTel(phone)
                                + "\" class=\"btn-call\">&#9742; Call</a>");
                        out.println(
                                "                                    <form action=\"delete\" method=\"post\" class=\"inline-form\" onsubmit=\"return confirm('Delete donor "
                                        + escapeJs(name) + "?');\">");
                        out.println(
                                "                                        <input type=\"hidden\" name=\"id\" value=\""
                                        + id + "\">");
                        out.println(
                                "                                        <button type=\"submit\" class=\"btn-delete\">Delete</button>");
                        out.println("                                    </form>");
                        out.println("                                </div>");
                        out.println("                            </td>");
                        out.println("                        </tr>");
                    }

                    out.println("                    </tbody>");
                    out.println("                </table>");
                    out.println("            </div>");

                    if (count == 0) {
                        out.println("            <div class=\"empty-state\">");
                        out.println(
                                "                <p>No donors are registered yet. Add the first donor to get started!</p>");
                        out.println("            </div>");
                    }
                }

                out.println("        </section>");

            } catch (SQLException e) {
                getServletContext().log("Database error in ViewAllDonorsServlet", e);
                out.println("        <section class=\"card\">");
                out.println("            <div class=\"alert alert-error\">");
                out.println("                <h2>Database Error</h2>");
                out.println(
                        "                <p>Unable to load donors right now. Please verify your MySQL server and DBConnection settings.</p>");
                out.println("            </div>");
                out.println("            <a href=\"index.html\" class=\"btn btn-secondary\">Back to Home</a>");
                out.println("        </section>");
            }

            printPageBottom(out);
        }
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
        out.println("                <a href=\"index.html\" class=\"nav-link\">Find Donors</a>");
        out.println("                <a href=\"register.html\" class=\"nav-link\">Register Donor</a>");
        out.println("                <a href=\"all\" class=\"nav-link active\">View All Donors</a>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("    </nav>");
    }

    private void printPageBottom(PrintWriter out) {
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

    private String escapeHtml(String value) {
        if (value == null)
            return "";
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String escapeJs(String value) {
        if (value == null)
            return "";
        return escapeHtml(value.replace("\\", "\\\\").replace("'", "\\'"));
    }
}
