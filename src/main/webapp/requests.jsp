<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.blooddonor.BloodRequest" %>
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
    List<BloodRequest> requestList = (List<BloodRequest>) request.getAttribute("requestList");
    Integer pendingObj = (Integer) request.getAttribute("pendingCount");
    Integer fulfilledObj = (Integer) request.getAttribute("fulfilledCount");
    String dbError = (String) request.getAttribute("dbError");

    int pendingCount = pendingObj != null ? pendingObj : 0;
    int fulfilledCount = fulfilledObj != null ? fulfilledObj : 0;

    String createdFlag = request.getParameter("created");
    String updatedFlag = request.getParameter("updated");
    String errorParam = request.getParameter("error");
    String sessionUser = (String) session.getAttribute("username");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Blood Requests - Blood Donor Finder</title>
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
                <a href="all" class="nav-link">All Donors</a>
                <a href="requests" class="nav-link active">Blood Requests</a>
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
            <span class="hero-eyebrow">Emergency Board</span>
            <h1>Blood Requests</h1>
            <p>Post an urgent blood requirement or update the fulfillment status of active requests.</p>
        </div>
    </header>

    <main class="page-main overlap-top">

        <!-- Summary Cards -->
        <section class="stats-grid">
            <div class="stat-card">
                <div class="stat-icon stat-icon-amber" aria-hidden="true">
                    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <circle cx="12" cy="12" r="10"></circle>
                        <polyline points="12 6 12 12 16 14"></polyline>
                    </svg>
                </div>
                <div>
                    <div class="stat-value"><%= pendingCount %></div>
                    <div class="stat-label">Pending Requests</div>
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
                    <div class="stat-value"><%= fulfilledCount %></div>
                    <div class="stat-label">Fulfilled Requests</div>
                </div>
            </div>
        </section>

        <!-- Post New Emergency Request Card -->
        <section class="card">
            <% if ("1".equals(createdFlag)) { %>
                <div class="alert alert-success">
                    <p>Emergency blood request posted successfully.</p>
                </div>
            <% } %>
            <% if ("1".equals(updatedFlag)) { %>
                <div class="alert alert-success">
                    <p>Request status updated successfully.</p>
                </div>
            <% } %>
            <% if (errorParam != null && !errorParam.isEmpty()) { %>
                <div class="alert alert-error">
                    <p><%= esc(errorParam) %></p>
                </div>
            <% } %>
            <% if (dbError != null) { %>
                <div class="alert alert-error">
                    <h2>Database Error</h2>
                    <p><%= esc(dbError) %></p>
                </div>
            <% } %>

            <h2 class="card-title">Post New Blood Request</h2>
            <p class="card-subtitle">Share patient and hospital details so matching donors can respond quickly.</p>

            <form action="requests" method="post" class="request-form-grid">
                <div class="form-group">
                    <label for="patient_name">Patient Name <span class="required">*</span></label>
                    <input type="text" id="patient_name" name="patient_name" maxlength="100"
                           placeholder="e.g. Meera Deshmukh" required>
                </div>

                <div class="form-group">
                    <label for="blood_group">Blood Group <span class="required">*</span></label>
                    <select id="blood_group" name="blood_group" required>
                        <option value="" disabled selected>-- Select Group --</option>
                        <option value="A+">A+</option>
                        <option value="A-">A-</option>
                        <option value="B+">B+</option>
                        <option value="B-">B-</option>
                        <option value="O+">O+</option>
                        <option value="O-">O-</option>
                        <option value="AB+">AB+</option>
                        <option value="AB-">AB-</option>
                    </select>
                </div>

                <div class="form-group">
                    <label for="hospital">Hospital <span class="required">*</span></label>
                    <input type="text" id="hospital" name="hospital" maxlength="120"
                           placeholder="e.g. KEM Hospital" required>
                </div>

                <div class="form-group">
                    <label for="city">City <span class="required">*</span></label>
                    <input type="text" id="city" name="city" maxlength="50"
                           placeholder="e.g. Mumbai" required>
                </div>

                <div class="form-group">
                    <label for="contact_phone">Contact Phone (10 digits) <span class="required">*</span></label>
                    <input type="tel" id="contact_phone" name="contact_phone"
                           pattern="[0-9]{10}" minlength="10" maxlength="10"
                           inputmode="numeric"
                           title="Please enter a valid 10-digit phone number"
                           placeholder="e.g. 9820011223" required>
                </div>

                <div class="form-group form-group-submit">
                    <button type="submit" class="btn btn-primary btn-full">Post Request</button>
                </div>
            </form>
        </section>

        <!-- Existing Blood Requests Table -->
        <section class="card section-spacer">
            <div class="table-toolbar">
                <h2>Active &amp; Past Requests</h2>
                <a href="all" class="btn btn-secondary">Browse Donors</a>
            </div>

            <div class="table-wrapper">
                <table class="donor-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Patient</th>
                            <th>Blood Group</th>
                            <th>Hospital</th>
                            <th>City</th>
                            <th>Contact</th>
                            <th>Status</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                    <% if (requestList != null && !requestList.isEmpty()) {
                           for (BloodRequest br : requestList) {
                               boolean isFulfilled = "FULFILLED".equalsIgnoreCase(br.getStatus()); %>
                        <tr>
                            <td>#<%= br.getId() %></td>
                            <td class="donor-name"><%= esc(br.getPatientName()) %></td>
                            <td><span class="<%= badgeClass(br.getBloodGroup()) %>"><%= esc(br.getBloodGroup()) %></span></td>
                            <td><%= esc(br.getHospital()) %></td>
                            <td><%= esc(br.getCity()) %></td>
                            <td>
                                <a href="tel:<%= cleanPhone(br.getContactPhone()) %>" class="btn-call">&#9742; <%= esc(br.getContactPhone()) %></a>
                            </td>
                            <td>
                                <% if (isFulfilled) { %>
                                    <span class="status-badge status-fulfilled">FULFILLED</span>
                                <% } else { %>
                                    <span class="status-badge status-pending">PENDING</span>
                                <% } %>
                            </td>
                            <td>
                                <form action="request-status" method="post" class="inline-form">
                                    <input type="hidden" name="id" value="<%= br.getId() %>">
                                    <% if (isFulfilled) { %>
                                        <input type="hidden" name="status" value="PENDING">
                                        <button type="submit" class="btn-reopen">Mark Pending</button>
                                    <% } else { %>
                                        <input type="hidden" name="status" value="FULFILLED">
                                        <button type="submit" class="btn-fulfill">&#10003; Mark Fulfilled</button>
                                    <% } %>
                                </form>
                            </td>
                        </tr>
                    <%     }
                       } %>
                    </tbody>
                </table>
            </div>

            <% if (requestList == null || requestList.isEmpty()) { %>
                <div class="empty-state">
                    <p>No emergency blood requests posted yet.</p>
                </div>
            <% } %>
        </section>

    </main>

    <footer class="site-footer">
        <p>Blood Donor Finder Directory &bull; Built with Jakarta Servlets, JSP, JDBC &amp; MySQL</p>
    </footer>

</body>
</html>
