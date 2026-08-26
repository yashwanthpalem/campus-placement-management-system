CREATE DATABASE IF NOT EXISTS campus_placement;
USE campus_placement;

DROP TABLE IF EXISTS applications;
DROP TABLE IF EXISTS companies;
DROP TABLE IF EXISTS students;

CREATE TABLE students (
    student_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(120) UNIQUE NOT NULL,
    branch VARCHAR(30) NOT NULL,
    cgpa DECIMAL(4,2) NOT NULL,
    tenth_percentage DECIMAL(5,2) NOT NULL,
    twelfth_percentage DECIMAL(5,2) NOT NULL,
    backlogs INT NOT NULL DEFAULT 0
);

CREATE TABLE companies (
    company_id INT PRIMARY KEY AUTO_INCREMENT,
    company_name VARCHAR(100) NOT NULL,
    role VARCHAR(100) NOT NULL,
    min_cgpa DECIMAL(4,2) NOT NULL,
    max_backlogs INT NOT NULL DEFAULT 0,
    min_tenth DECIMAL(5,2) NOT NULL,
    min_twelfth DECIMAL(5,2) NOT NULL,
    eligible_branches VARCHAR(255) NOT NULL
);

CREATE TABLE applications (
    application_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    company_id INT NOT NULL,
    status ENUM('APPLIED','SHORTLISTED','SELECTED','REJECTED') DEFAULT 'APPLIED',
    applied_on DATE NOT NULL,
    UNIQUE(student_id, company_id),
    FOREIGN KEY (student_id) REFERENCES students(student_id),
    FOREIGN KEY (company_id) REFERENCES companies(company_id)
);

INSERT INTO students
(name,email,branch,cgpa,tenth_percentage,twelfth_percentage,backlogs) VALUES
('Rahul Kumar','rahul@example.com','CSE',8.10,91,84,0),
('Priya Sharma','priya@example.com','CSE',7.20,88,76,0),
('Arjun Reddy','arjun@example.com','ECE',6.80,90,79,0),
('Sneha Rao','sneha@example.com','CSE',8.70,94,89,0),
('Kiran Das','kiran@example.com','IT',7.60,72,68,1);

INSERT INTO companies
(company_name,role,min_cgpa,max_backlogs,min_tenth,min_twelfth,eligible_branches) VALUES
('Infosys','Systems Engineer',7.00,0,60,60,'CSE,IT,ECE'),
('TCS','Graduate Engineer Trainee',6.50,0,60,60,'CSE,IT,ECE,EEE'),
('Accenture','Associate Software Engineer',7.00,0,65,65,'CSE,IT,ECE'),
('Deloitte','Analyst',7.50,0,70,70,'CSE,IT');
