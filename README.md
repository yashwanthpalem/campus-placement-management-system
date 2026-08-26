# Campus Placement Management System - Version 4.0

A console-based Java + MySQL application for managing students, companies, placement eligibility and applications.

## Version 4 improvements
- Section-based navigation: Student, Company and Placement Management stay open until the user chooses Exit.
- Dedicated Student Details view.
- Dedicated Company Details view.
- Compact company directory that avoids long-line branch wrapping.
- Percentage symbols shown consistently for 10th/12th criteria.
- Branch selection menus instead of free-text student branches.
- Multiple branch selection when adding a company.
- Fixed-width eligibility result boxes.
- Terminal-safe symbols: `[OK]`, `[ERROR]`, `[WARNING]`, `->` instead of fragile Unicode symbols.
- Enhanced Placement Dashboard with total students, companies, applications, selected students and placement rate.
- Company-wise applicant, shortlisted and selected summary.
- Existing V3 selective multi-field editing and before/after preview retained.
- Aggregate student validation and duplicate-email validation retained.

## Technology
- Java 17+ / JDK 21 compatible
- JDBC
- MySQL
- MySQL Connector/J 9.4.0
- OOP + DAO + Service-layer structure

## Database warning
The existing `campus_placement` database can be reused. **Do not run `schema.sql` again on your working database**, because the sample schema contains DROP TABLE statements and will remove existing records.

## Database connection
Open:
`src/main/java/com/campusplacement/util/DBConnection.java`

Keep the working connection details configured for your MySQL installation. The expected project database is `campus_placement`.

## Running in VS Code
1. Open this folder in VS Code.
2. Ensure MySQL Server is running.
3. Ensure `DBConnection.java` contains your working username/password.
4. Open `src/main/java/com/campusplacement/Main.java`.
5. Click Run.

Maven is included in `pom.xml`, but the project can be run through the Java extension in VS Code as in the earlier versions.

## Suggested interview topics
Be able to explain:
- OOP structure and why DAO/service layers were separated.
- JDBC connection and PreparedStatement.
- SQL joins, aggregation and foreign keys.
- Eligibility rule evaluation.
- Duplicate application prevention.
- Multi-field editing and validation.
- Placement dashboard SQL aggregation.
