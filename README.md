# Blood Donor Finder Directory

A clean, modern **Advanced Java** web application built with **Maven (WAR)**, **Jakarta Servlets (`jakarta.servlet`)**, **JDBC**, **MySQL**, and a polished red-and-white **HTML/CSS** dashboard interface. Users can search for donors by blood group (with quick-select chips and optional city filter), view compatibility tips, register as donors, browse all donors with live stats, call donors directly, and delete outdated entries.

## Tech Stack
- **Language:** Java 17+
- **Build Tool:** Apache Maven (`war` packaging)
- **Web Server:** Apache Tomcat 10.1+ / 11 (`jakarta.servlet-api` 6.0.0)
- **Database:** MySQL (`blood_donor_db`) with `mysql-connector-j` 26.10.0 *(use `9.7.0` in `pom.xml` if targeting MySQL 8.0)*
- **Frontend:** HTML5, CSS3, minimal inline JavaScript (no external frameworks or CDNs)

## Project Structure
```text
├── pom.xml
├── database.sql
├── README.md
└── src/
    └── main/
        ├── java/com/blooddonor/
        │   ├── DBConnection.java          # JDBC connection helper
        │   ├── RegisterDonorServlet.java  # POST /register (add donor + validation)
        │   ├── SearchDonorServlet.java    # GET  /search (filter + compatibility tip)
        │   ├── ViewAllDonorsServlet.java  # GET  /all (stats + full directory table)
        │   └── DeleteDonorServlet.java    # POST /delete (delete by ID + redirect)
        └── webapp/
            ├── index.html                 # Modern hero dashboard, search & quick chips
            ├── register.html              # Two-column donor registration form
            ├── style.css                  # Sticky navbar, cards, badges & tables
            └── WEB-INF/
                └── web.xml                # Jakarta EE 6.0 deployment descriptor
```

## Database Setup
1. Ensure MySQL Server is running.
2. Run the SQL script to create `blood_donor_db`, the `donors` table, and insert 5 sample donors:
   ```bash
   mysql -u root -p < database.sql
   ```
3. Open `src/main/java/com/blooddonor/DBConnection.java` and update `PASSWORD` with your local MySQL password.

## Build & Deploy on Apache Tomcat 10.1+ / 11
1. Build the WAR file with Maven:
   ```bash
   mvn clean package
   ```
   This produces `target/blood-donor-finder.war`.
2. Copy the WAR file into Tomcat's `webapps/` folder:
   ```powershell
   # Windows (PowerShell)
   Copy-Item target\blood-donor-finder.war "$env:CATALINA_HOME\webapps\"
   ```
3. Start Tomcat:
   ```powershell
   & "$env:CATALINA_HOME\bin\startup.bat"
   ```
4. Open in your browser:
   ```text
   http://localhost:8080/blood-donor-finder/
   ```

## Key Features
- **Sticky Navigation Bar:** Consistent navigation across every page (`Find Donors`, `Register Donor`, `View All Donors`).
- **Home Dashboard (`index.html`):** Gradient hero header, centered search card, clickable Quick Blood Group Chips (`A+` through `AB-`), and a 3-card Blood Donation Facts strip.
- **Search & Compatibility Tips (`GET /search`):** Filters by blood group and optional city, shows a compatibility tip banner, colored blood-group badges, and one-tap `Call` (`tel:`) links.
- **Full Directory & Stats (`GET /all`):** Shows live `Total Donors` and `Distinct Cities` summary cards alongside all donors with `Call` and `Delete` actions.
- **Safe Delete (`POST /delete`):** Deletes a donor by ID with `PreparedStatement` and redirects back to `/all`.
- **Two-Column Registration (`register.html` & `POST /register`):** Eligibility info panel beside a clean form with 10-digit phone validation (`pattern="[0-9]{10}"`) and server-side checks.

## Viva Presentation Split (Group of 3)
1. **Member 1 (UI, Navigation & Packaging):** `index.html`, `register.html`, `style.css`, `pom.xml`, `web.xml`, quick blood-group chips.
2. **Member 2 (Database, Insert & Delete):** `database.sql`, `DBConnection.java`, `RegisterDonorServlet.java`, `DeleteDonorServlet.java`.
3. **Member 3 (Search, Stats & Security):** `SearchDonorServlet.java`, `ViewAllDonorsServlet.java`, compatibility tips, `PreparedStatement`, `try-with-resources`, and live Tomcat demo.
