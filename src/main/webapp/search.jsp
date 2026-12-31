<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.blooddonor.Donor" %>
<%!
    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String badgeClass(String bg) {
        if (bg == null) return "blood-badge";
        if (bg.startsWith("AB")) return "blood-badge badge-ab";
        if (bg.startsWith("A")) return "blood-badge badge-a";
        if (bg.startsWith("B")) return "blood-badge badge-b";
        if (bg.startsWith("O")) return "blood-badge badge-o";
        return "blood-badge";
    }

    private String cleanPhone(String p) {
        return p == null ? "" : p.replaceAll("[^0-9+]", "");
    }
%>
<%
    @SuppressWarnings("unchecked")
    List<Donor> donorList = (List<Donor>) request.getAttribute("donorList");
    String selectedBloodGroup = (String) request.getAttribute("selectedBloodGroup");
    String selectedCity = (String) request.getAttribute("selectedCity");
    String compatibilityTip = (String) request.getAttribute("compatibilityTip");
    String errorMessage = (String) request.getAttribute("errorMessage");

    if (selectedBloodGroup == null) selectedBloodGroup = "";
    if (selectedCity == null) selectedCity = "";
    if (compatibilityTip == null) compatibilityTip = "";

    String sessionUser = (String) session.getAttribute("username");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Search Results - Blood Donor Finder</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>

    <nav class="navbar">
        <div class="nav-inner">
            <a href="index.html" class="nav-brand">
                <span class="nav-logo" aria-hidden="true">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
                        <path d="M12 2.69l5.66 5.66a8 8 0 1 1-11.31 0z"/>
                    </svg>
                </span>
                <span class="nav-brand-text">Blood<span>Finder</span></span>
            </a>
            <div class="nav-links">
                <a href="index.html" class="nav-link active">Find Donors</a>
                <a href="register.html" class="nav-link">Register Donor</a>
                <a href="all" class="nav-link">All Donors</a>
                <a href="requests" class="nav-link">Blood Requests</a>
                <% if (sessionUser != null) { %>
                    <span class="nav-user">Admin: <%= esc(sessionUser) %></span>
                    <a href="logout" class="nav-link">Logout</a>
                <% } else { %>
                    <a href="login.jsp" class="nav-link">Login</a>
                <% } %>
            </div>
        </div>
    </nav>

    <header class="hero hero-compact">
        <div class="hero-content">
            <span class="hero-eyebrow">Search Results</span>
            <h1>Matching Blood Donors</h1>
            <% if (!selectedBloodGroup.isEmpty() && !selectedCity.isEmpty()) { %>
                <p>Showing <%= esc(selectedBloodGroup) %> donors in cities matching "<%= esc(selectedCity) %>".</p>
            <% } else if (!selectedBloodGroup.isEmpty()) { %>
                <p>Showing <%= esc(selectedBloodGroup) %> donors across all cities.</p>
            <% } else { %>
                <p>Select a blood group to view matching donors.</p>
            <% } %>
        </div>
    </header>

    <main class="page-main overlap-top">
        <section class="card">

            <% if (errorMessage != null) { %>
                <div class="alert alert-error">
                    <h2>Search Notice</h2>
                    <p><%= esc(errorMessage) %></p>
                </div>
            <% } %>

            <% if (!compatibilityTip.isEmpty()) { %>
                <div class="compat-banner">
                    <span class="compat-icon" aria-hidden="true">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                            <circle cx="12" cy="12" r="10"></circle>
                            <line x1="12" y1="16" x2="12" y2="12"></line>
                            <line x1="12" y1="8" x2="12.01" y2="8"></line>
                        </svg>
                    </span>
                    <div><strong>Compatibility Tip:</strong> <%= esc(compatibilityTip) %></div>
                </div>
            <% } %>

            <% if (!selectedBloodGroup.isEmpty()) { %>
                <div class="table-toolbar">
                    <h2>Results for <span class="<%= badgeClass(selectedBloodGroup) %>"><%= esc(selectedBloodGroup) %></span></h2>
                    <a href="index.html" class="btn btn-secondary">Modify Search</a>
                </div>

                <div class="table-wrapper">
                    <table class="donor-table">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Name</th>
                                <th>Blood Group</th>
                                <th>Age</th>
                                <th>City</th>
                                <th>Phone</th>
                                <th>Availability</th>
                                <th>Contact</th>
                            </tr>
                        </thead>
                        <tbody>
                        <% if (donorList != null && !donorList.isEmpty()) {
                               for (Donor d : donorList) { %>
                            <tr>
                                <td>#<%= d.getId() %></td>
                                <td class="donor-name"><%= esc(d.getName()) %></td>
                                <td><span class="<%= badgeClass(d.getBloodGroup()) %>"><%= esc(d.getBloodGroup()) %></span></td>
                                <td><%= d.getAge() %></td>
                                <td><%= esc(d.getCity()) %></td>
                                <td><%= esc(d.getPhone()) %></td>
                                <td>
                                    <% if (d.isAvailable()) { %>
                                        <span class="status-badge status-available">AVAILABLE</span>
                                    <% } else { %>
                                        <span class="status-badge status-unavailable">UNAVAILABLE</span>
                                    <% } %>
                                </td>
                                <td><a href="tel:<%= cleanPhone(d.getPhone()) %>" class="btn-call">&#9742; Call</a></td>
                            </tr>
                        <%     }
                           } %>
                        </tbody>
                    </table>
                </div>

                <% if (donorList == null || donorList.isEmpty()) { %>
                    <div class="empty-state">
                        <p>No donors found matching your search criteria.</p>
                        <p>Try searching without a city filter or post an emergency request on the Blood Requests page.</p>
                    </div>
                <% } else { %>
                    <p class="result-count">Found <strong><%= donorList.size() %></strong> matching <%= donorList.size() == 1 ? "donor" : "donors" %>.</p>
                <% } %>
            <% } %>

            <div class="btn-group">
                <a href="index.html" class="btn btn-primary">New Search</a>
                <a href="all" class="btn btn-secondary">All Donors</a>
                <a href="requests" class="btn btn-secondary">Blood Requests</a>
            </div>
        </section>
    </main>

    <footer class="site-footer">
        <p>Blood Donor Finder Directory &bull; Built with Jakarta Servlets, JSP, JDBC &amp; MySQL</p>
    </footer>

</body>
</html>
