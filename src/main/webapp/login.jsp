<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%!
    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
%>
<%
    String errorMessage = (String) request.getAttribute("errorMessage");
    String logoutFlag = request.getParameter("logout");
    String sessionUser = (String) session.getAttribute("username");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Login - Blood Donor Finder</title>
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
                <a href="requests" class="nav-link">Blood Requests</a>
                <% if (sessionUser != null) { %>
                    <span class="nav-user">Admin: <%= esc(sessionUser) %></span>
                    <a href="logout" class="nav-link">Logout</a>
                <% } else { %>
                    <a href="login.jsp" class="nav-link active">Login</a>
                <% } %>
            </div>
        </div>
    </nav>

    <header class="hero hero-compact">
        <div class="hero-content">
            <span class="hero-eyebrow">Admin Access</span>
            <h1>Sign In to BloodFinder</h1>
            <p>Log in with your admin account to manage the donor directory and requests.</p>
        </div>
    </header>

    <main class="page-main overlap-top">
        <section class="card login-card">
            <h2 class="card-title">Admin Login</h2>
            <p class="card-subtitle">Enter your credentials below to start a session.</p>

            <% if (errorMessage != null) { %>
                <div class="alert alert-error">
                    <p><%= esc(errorMessage) %></p>
                </div>
            <% } %>
            <% if ("1".equals(logoutFlag)) { %>
                <div class="alert alert-success">
                    <p>You have been logged out successfully.</p>
                </div>
            <% } %>

            <form action="login" method="post" class="donor-form">
                <div class="form-group">
                    <label for="username">Username <span class="required">*</span></label>
                    <input type="text" id="username" name="username" maxlength="50"
                           placeholder="Enter username" autocomplete="username" required>
                </div>

                <div class="form-group">
                    <label for="password">Password <span class="required">*</span></label>
                    <input type="password" id="password" name="password" maxlength="100"
                           placeholder="Enter password" autocomplete="current-password" required>
                </div>

                <button type="submit" class="btn btn-primary btn-full">Sign In</button>
            </form>

            <p class="login-hint">Default demo account: <strong>admin</strong> / <strong>admin123</strong></p>

            <div class="card-footer-link">
                <a href="index.html" class="text-link">&larr; Back to Find Donors</a>
            </div>
        </section>
    </main>

    <footer class="site-footer">
        <p>Blood Donor Finder Directory &bull; Built with Jakarta Servlets, JSP, JDBC &amp; MySQL</p>
    </footer>

</body>
</html>
