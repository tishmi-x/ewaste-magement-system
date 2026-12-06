# E-Waste Management System
BACSE202 Database Systems mini project. Tracks e-waste from requester to
pickup request, collection centre, recycler, recycled material and certificate.

## Tech stack
Oracle Database, Java 21, Spring Boot (JDBC / JdbcTemplate), HTML + Bootstrap

## How to run
1. Run the scripts in `database/` as the `ewaste` user: 01, then 02.
2. Copy `src/main/resources/application.properties.example` to
   `application.properties` and enter your Oracle password.
3. Run `EwasteAppApplication.java` and open http://localhost:8080