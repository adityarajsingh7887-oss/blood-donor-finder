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

    private String escJs(String s) {
        if (s == null) return "";
        return esc(s.replace("\\", "\\\\").replace("'", "\\'"));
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
    Integer totalCountObj = (Integer) request.getAttribute("totalCount");
    Integer availableCountObj = (Integer) request.getAttribute("availableCount");
    Integer distinctCitiesObj = (Integer) request.getAttribute("distinctCities");
    String dbError = (String) request.getAttribute("dbError");

    int totalCount = totalCountObj != null ? totalCountObj : 0;
    int availableCount = availableCountObj != null ? availableCountObj : 0;
    int distinctCities = distinctCitiesObj != null ? distinctCitiesObj : 0;

    String sessionUser = (String) session.getAttribute("username");
    String registeredFlag = request.getParameter("registered");
    String deletedFlag = request.getParameter("deleted");
    String errorFlag = request.getParameter("error");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>All Donors - Blood Donor Finder</title>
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
                <a href="index.html" class="nav-link">Find Donors</a>
                <a href="register.html" class="nav-link">Register Donor</a>
                <a href="all" class="nav-link active">All Donors</a>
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
            <span class="hero-eyebrow">Complete Directory</span>
            <h1>All Registered Donors</h1>
            <p>Track total and available donors, call directly, or manage outdated records.</p>
        </div>
    </header>

    <main class="page-main overlap-top">

        <!-- Summary Stat Cards -->
        <section class="stats-grid stats-grid-3">
            <div class="stat-card">
                <div class="stat-icon" aria-hidden="true">
                    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
                        <circle cx="9" cy="7" r="4"></circle>
                        <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
                        <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
                    </svg>
                </div>
                <div>
                    <div class="stat-value"><%= totalCount %></div>
                    <div class="stat-label">Total Donors</div>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon stat-icon-green" aria-hidden="true">
                    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path>
                        <polyline points="22 4 12 14.01 9 11.01"></polyline>
                    </svg>
                </div>
                <div>
                    <div class="stat-value"><%= availableCount %></div>
                    <div class="stat-label">Available Now</div>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon stat-icon-blue" aria-hidden="true">
                    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"></path>
                        <circle cx="12" cy="10" r="3"></circle>
                    </svg>
                </div>
                <div>
                    <div class="stat-value"><%= distinctCities %></div>
                    <div class="stat-label">Cities Covered</div>
                </div>
            </div>
        </section>

        <section class="card">
            <% if ("1".equals(registeredFlag)) { %>
                <div class="alert alert-success">
                    <p>Donor registered successfully and added to the directory.</p>
                </div>
            <% } %>
            <% if ("1".equals(deletedFlag)) { %>
                <div class="alert alert-success">
                    <p>Donor record deleted successfully.</p>
                </div>
            <% } %>
            <% if ("1".equals(errorFlag)) { %>
                <div class="alert alert-error">
                    <p>Could not delete the donor record. Please try again.</p>
                </div>
            <% } %>
            <% if (dbError != null) { %>
                <div class="alert alert-error">
                    <h2>Database Error</h2>
                    <p><%= esc(dbError) %></p>
                </div>
            <% } %>

            <div class="table-toolbar">
                <h2>Donor Directory</h2>
                <a href="register.html" class="btn btn-primary">+ Register Donor</a>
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
                            <th>Actions</th>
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
                            <td>
                                <div class="actions-cell">
                                    <a href="tel:<%= cleanPhone(d.getPhone()) %>" class="btn-call">&#9742; Call</a>
                                    <form action="delete" method="post" class="inline-form"
                                          onsubmit="return confirm('Delete donor <%= escJs(d.getName()) %>?');">
                                        <input type="hidden" name="id" value="<%= d.getId() %>">
                                        <button type="submit" class="btn-delete">Delete</button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                    <%     }
                       } %>
                    </tbody>
                </table>
            </div>

            <% if (donorList == null || donorList.isEmpty()) { %>
                <div class="empty-state">
                    <p>No donors are registered yet. Add the first donor to get started!</p>
                </div>
            <% } %>
        </section>

    </main>

    <footer class="site-footer">
        <p>Blood Donor Finder Directory &bull; Built with Jakarta Servlets, JSP, JDBC &amp; MySQL</p>
    </footer>

</body>
</html>
