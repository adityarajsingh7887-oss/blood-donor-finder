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
import java.util.List;

/**
 * Controller servlet for GET /search.
 * Filters donors by blood group (and optional city), attaches compatibility info,
 * and forwards results to search.jsp.
 */
@WebServlet("/search")
public class SearchDonorServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String bloodGroup = trimOrEmpty(request.getParameter("blood"));
        String city = trimOrEmpty(request.getParameter("state"));

        List<Donor> donorList = new ArrayList<>();
        String compatibilityTip = "";
        String errorMessage = null;

        if (bloodGroup.isEmpty()) {
            errorMessage = "Please select a blood group on the Find Donors page to search.";
        } else {
            compatibilityTip = getCompatibilityTip(bloodGroup);
            boolean filterByCity = !city.isEmpty();

            String sql = filterByCity
                    ? "SELECT id, name, blood_group, age, city, phone, is_available FROM donors "
                      + "WHERE blood_group = ? AND LOWER(city) LIKE LOWER(?) ORDER BY id ASC"
                    : "SELECT id, name, blood_group, age, city, phone, is_available FROM donors "
                      + "WHERE blood_group = ? ORDER BY id ASC";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, bloodGroup);
                if (filterByCity) {
                    ps.setString(2, "%" + city + "%");
                }

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        donorList.add(new Donor(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("blood_group"),
                                rs.getInt("age"),
                                rs.getString("city"),
                                rs.getString("phone"),
                                rs.getBoolean("is_available")
                        ));
                    }
                }

            } catch (SQLException e) {
                getServletContext().log("Database error in SearchDonorServlet", e);
                errorMessage = "Unable to search donors right now. Please check your MySQL connection and schema.";
            }
        }

        // Pass search data to the JSP view
        request.setAttribute("donorList", donorList);
        request.setAttribute("selectedBloodGroup", bloodGroup);
        request.setAttribute("selectedCity", city);
        request.setAttribute("compatibilityTip", compatibilityTip);
        request.setAttribute("errorMessage", errorMessage);

        request.getRequestDispatcher("search.jsp").forward(request, response);
    }

    private String getCompatibilityTip(String bloodGroup) {
        return switch (bloodGroup) {
            case "O-"  -> "O- patients can receive from: O- only. (O- is the universal red cell donor!)";
            case "O+"  -> "O+ patients can receive from: O+, O-.";
            case "A-"  -> "A- patients can receive from: A-, O-.";
            case "A+"  -> "A+ patients can receive from: A+, A-, O+, O-.";
            case "B-"  -> "B- patients can receive from: B-, O-.";
            case "B+"  -> "B+ patients can receive from: B+, B-, O+, O-.";
            case "AB-" -> "AB- patients can receive from: AB-, A-, B-, O-.";
            case "AB+" -> "AB+ patients can receive from: AB+, AB-, A+, A-, B+, B-, O+, O-. (Universal recipient!)";
            default    -> "";
        };
    }

    private String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
