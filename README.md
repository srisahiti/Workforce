# Workforce Growth & Skill Planning Platform

A web app that shows employees their skill gaps and helps managers staff projects.

## Features
- Manager and employee logins with hashed passwords, role-based access and CSRF protection
- Top 3 employee recommendations per project, with one-click assignment
- Skill-gap view and upskilling suggestions for employees
- Falls back to skill matching if the ML service is unavailable

## Tech stack
Java 21, Spring Boot 4, Spring Security, Spring Data JPA, MySQL, HTML/CSS/JavaScript, JUnit, Mockito, Docker

## How scoring works
Final score = 70% skill match + 30% ML suitability probability.
People the ML service marks unsuitable are left out.
If the service is unavailable, the score is the skill match alone.

## Run locally
1. Create a MySQL database named `workforce_db`.
2. Set `DB_PASSWORD` and `MANAGER_PASSWORD`. `DEMO_PASSWORD` is optional, for sample employees.
3. Run `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).
4. Open http://localhost:8080

## Tests
`./mvnw test -Dtest=RecommendationEngineTest`


The ML model is a demo trained on AI-generated data and should not be used for real staffing decisions.