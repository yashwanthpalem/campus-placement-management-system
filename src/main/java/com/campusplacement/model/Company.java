package com.campusplacement.model;

public class Company {
    private int companyId;
    private String companyName;
    private String role;
    private double minCgpa;
    private int maxBacklogs;
    private double minTenth;
    private double minTwelfth;
    private String eligibleBranches;

    public Company() {}

    public Company(String companyName, String role, double minCgpa, int maxBacklogs,
                   double minTenth, double minTwelfth, String eligibleBranches) {
        this.companyName = companyName;
        this.role = role;
        this.minCgpa = minCgpa;
        this.maxBacklogs = maxBacklogs;
        this.minTenth = minTenth;
        this.minTwelfth = minTwelfth;
        this.eligibleBranches = eligibleBranches;
    }

    public Company(int companyId, String companyName, String role, double minCgpa,
                   int maxBacklogs, double minTenth, double minTwelfth, String eligibleBranches) {
        this(companyName, role, minCgpa, maxBacklogs, minTenth, minTwelfth, eligibleBranches);
        this.companyId = companyId;
    }

    public int getCompanyId() { return companyId; }
    public String getCompanyName() { return companyName; }
    public String getRole() { return role; }
    public double getMinCgpa() { return minCgpa; }
    public int getMaxBacklogs() { return maxBacklogs; }
    public double getMinTenth() { return minTenth; }
    public double getMinTwelfth() { return minTwelfth; }
    public String getEligibleBranches() { return eligibleBranches; }

    public void setCompanyId(int value) { companyId = value; }
    public void setCompanyName(String value) { companyName = value; }
    public void setRole(String value) { role = value; }
    public void setMinCgpa(double value) { minCgpa = value; }
    public void setMaxBacklogs(int value) { maxBacklogs = value; }
    public void setMinTenth(double value) { minTenth = value; }
    public void setMinTwelfth(double value) { minTwelfth = value; }
    public void setEligibleBranches(String value) { eligibleBranches = value; }

    @Override
    public String toString() {
        return String.format("%d | %-12s | %-30s | Min CGPA %.2f | Max Backlogs %d | 10th %.1f | 12th %.1f | Branches: %s",
                companyId, companyName, role, minCgpa, maxBacklogs, minTenth, minTwelfth, eligibleBranches);
    }
}
