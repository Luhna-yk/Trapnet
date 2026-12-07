# Trapnet

Trapnet is a Java web application for deploying decoy endpoints and reviewing the activity they attract. It records requests to decoys, classifies suspicious traffic, and provides an authenticated dashboard and administration pages for managing decoys, templates, detection rules, users, and IP bans.

## Features

- User registration and login with BCrypt password hashing
- User-managed decoy endpoints based on configurable HTML templates
- Request logging and built-in SQL injection, cross-site scripting, scanner, and brute-force detection
- Admin dashboard for reviewing hits and managing rules, templates, users, and banned IP addresses
- CSRF protection, session-based authentication, and role-based admin access

## Technology

- Java 17
- Jakarta Servlet 4.0-compatible container (the project is configured for Apache Tomcat 9)
- JSP and JSTL
- MySQL 8 with Connector/J
- jBCrypt

## Requirements

- JDK 17
- Apache Tomcat 9
- MySQL 8
- Eclipse IDE for Enterprise Java and Web Developers, or another IDE that supports Dynamic Web Projects

## Setup

1. Create a MySQL database named `trapnet`.
2. Create the tables expected by the application's DAOs. The project currently does not include a database schema or migration script.
3. Configure the database connection using environment variables:

   - `TRAPNET_DB_URL` (optional; defaults to `jdbc:mysql://localhost:3306/trapnet?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`)
   - `TRAPNET_DB_USER`
   - `TRAPNET_DB_PASSWORD`

   Set these variables in the environment used to launch Tomcat. Do not put database credentials in source control.
4. Import the project into Eclipse as an existing Dynamic Web Project and configure a Tomcat 9 runtime with Java 17.
5. Add the project to the Tomcat server and start the server. Open `http://localhost:8080/Trapnet/`.

The application depends on the libraries in `src/main/webapp/WEB-INF/lib`. The Servlet API JAR in `lib/` is for compilation only; Tomcat supplies the Servlet API at runtime. The database must contain the tables and columns referenced in `src/main/java/com/trapnet/dao`.

## Project layout

```text
src/main/java/com/trapnet/   Java servlets, filters, DAOs, models, and detection rules
src/main/webapp/             JSP views, CSS, and web application configuration
```

## Notes

Trapnet is intended for authorized defensive monitoring in environments you own or have permission to monitor. Deploy it behind appropriate network controls and use a dedicated database account with only the permissions it needs.
