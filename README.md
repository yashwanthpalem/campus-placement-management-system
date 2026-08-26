# Campus Placement Management System

A console-based Java and MySQL application for managing students, companies, placement eligibility, applications, and placement statistics.

## Features

### Student Management
- View all students
- Add new students
- Edit selected student fields
- Delete students
- Search students by name, email, or branch
- View detailed student information
- Validate CGPA, percentages, backlogs, and email
- Prevent duplicate student emails

### Company Management
- View registered companies
- Add new companies
- View detailed company information
- Select multiple eligible branches
- Define company-specific eligibility criteria

### Placement Management
- Check student eligibility for companies
- Display reasons when a student is not eligible
- Apply for eligible companies
- Prevent duplicate applications
- View all applications
- Update application status
- Track Applied, Shortlisted, Selected, and Rejected applications

### Placement Dashboard
- Total students
- Total companies
- Total applications
- Selected students
- Placement rate
- Company-wise applicant statistics
- Shortlisted and selected candidate counts

## Technologies Used

- Java 21
- JDBC
- MySQL
- MySQL Connector/J 9.4.0
- Maven
- Object-Oriented Programming
- DAO and Service-layer architecture

## Project Structure

```text
src/
└── main/
    ├── java/
    │   └── com/campusplacement/
    │       ├── Main.java
    │       ├── dao/
    │       │   ├── ApplicationDAO.java
    │       │   ├── CompanyDAO.java
    │       │   └── StudentDAO.java
    │       ├── model/
    │       │   ├── Company.java
    │       │   ├── DashboardSummary.java
    │       │   ├── EligibilityResult.java
    │       │   └── Student.java
    │       ├── service/
    │       │   ├── EligibilityService.java
    │       │   └── PlacementService.java
    │       ├── ui/
    │       │   └── ConsoleUI.java
    │       └── util/
    │           └── DBConnection.java
    │
    └── resources/
        └── schema.sql

pom.xml
README.md
.gitignore
