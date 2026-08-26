package com.campusplacement.service;

import com.campusplacement.dao.*;
import com.campusplacement.model.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import java.util.Arrays;
import java.util.HashSet;

public class PlacementService {
    private final StudentDAO studentDAO=new StudentDAO();
    private final CompanyDAO companyDAO=new CompanyDAO();
    private final ApplicationDAO applicationDAO=new ApplicationDAO();
    private final EligibilityService eligibilityService=new EligibilityService();

    public List<Student> getStudents()throws SQLException{return studentDAO.findAll();}
    public List<Student> searchStudents(String k)throws SQLException{return studentDAO.search(k);}
    public Student getStudent(int id)throws SQLException{return studentDAO.findById(id);}
    public void addStudent(Student s)throws SQLException{validateStudent(s,0);studentDAO.add(s);}
    public void updateStudent(Student s)throws SQLException{validateStudent(s,s.getStudentId());studentDAO.update(s);}
    public void deleteStudent(int id)throws SQLException{
        if(studentDAO.findById(id)==null)throw new IllegalArgumentException("Student not found.");
        studentDAO.delete(id);
    }
    public List<Company> getCompanies()throws SQLException{return companyDAO.findAll();}
    public Company getCompany(int id)throws SQLException{return companyDAO.findById(id);}
    public void addCompany(Company c)throws SQLException{validateCompany(c);companyDAO.add(c);}
    public EligibilityResult checkEligibility(int sid,int cid)throws SQLException{
        Student s=studentDAO.findById(sid);Company c=companyDAO.findById(cid);
        if(s==null||c==null)throw new IllegalArgumentException("Student or company not found.");
        return eligibilityService.check(s,c);
    }
    public void apply(int sid,int cid)throws SQLException{
        EligibilityResult r=checkEligibility(sid,cid);
        if(!r.isEligible())throw new IllegalArgumentException("Student is not eligible: "+String.join("; ",r.getReasons()));
        if(applicationDAO.exists(sid,cid))throw new IllegalArgumentException("This student has already applied to this company.");
        applicationDAO.apply(sid,cid);
    }
    public void updateApplicationStatus(int id,String s)throws SQLException{applicationDAO.updateStatus(id,s);}
    public List<String> getApplications()throws SQLException{return applicationDAO.findAll();}
    public DashboardSummary getDashboard() throws SQLException {
        return applicationDAO.dashboard(studentDAO.findAll().size(), companyDAO.findAll().size());
    }

    private void validateStudent(Student s, int excludeStudentId) throws SQLException {
        List<String> errors = new java.util.ArrayList<>();

        if (blank(s.getName())) errors.add("Name is required.");
        if (blank(s.getEmail())) errors.add("Email is required.");
        else if (!s.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))
            errors.add("Enter a valid email address.");
        else if (studentDAO.emailExists(s.getEmail(), excludeStudentId))
            errors.add("This email is already registered to another student.");

        if (blank(s.getBranch())) errors.add("Branch is required.");
        else if (!isAllowedBranch(s.getBranch()))
            errors.add("Invalid branch. Choose CSE, ECE, EEE, IT, MECH or CIVIL.");
        if (s.getCgpa() < 0 || s.getCgpa() > 10)
            errors.add("CGPA must be between 0 and 10.");
        if (s.getTenthPercentage() < 0 || s.getTenthPercentage() > 100)
            errors.add("10th percentage must be between 0% and 100%.");
        if (s.getTwelfthPercentage() < 0 || s.getTwelfthPercentage() > 100)
            errors.add("12th percentage must be between 0% and 100%.");
        if (s.getBacklogs() < 0)
            errors.add("Backlogs cannot be negative.");

        if (!errors.isEmpty())
            throw new IllegalArgumentException("Please correct the following:\n - " + String.join("\n - ", errors));
    }

    private void validateCompany(Company c){
        List<String> errors = new java.util.ArrayList<>();
        if(blank(c.getCompanyName())) errors.add("Company name is required.");
        if(blank(c.getRole())) errors.add("Role is required.");
        if(blank(c.getEligibleBranches())) errors.add("At least one eligible branch is required.");
        else {
            for (String branch : c.getEligibleBranches().split(",")) {
                if (!isAllowedBranch(branch.trim())) {
                    errors.add("Invalid branch in company eligibility: " + branch.trim());
                }
            }
        }
        if(c.getMinCgpa()<0||c.getMinCgpa()>10)errors.add("Minimum CGPA must be between 0 and 10.");
        if(c.getMinTenth()<0||c.getMinTenth()>100)errors.add("Minimum 10th percentage must be between 0% and 100%.");
        if(c.getMinTwelfth()<0||c.getMinTwelfth()>100)errors.add("Minimum 12th percentage must be between 0% and 100%.");
        if(c.getMaxBacklogs()<0)errors.add("Maximum backlogs cannot be negative.");
        if(!errors.isEmpty()) throw new IllegalArgumentException("Please correct the following:\n - " + String.join("\n - ", errors));
    }
    private boolean isAllowedBranch(String branch){
        Set<String> allowed = new HashSet<>(Arrays.asList("CSE","ECE","EEE","IT","MECH","CIVIL"));
        return allowed.contains(branch.trim().toUpperCase());
    }
    private boolean blank(String s){return s==null||s.trim().isEmpty();}
}
