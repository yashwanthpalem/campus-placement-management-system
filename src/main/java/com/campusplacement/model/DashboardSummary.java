package com.campusplacement.model;

import java.util.List;

public class DashboardSummary {
    private final int totalStudents;
    private final int totalCompanies;
    private final int totalApplications;
    private final int totalSelected;
    private final double placementRate;
    private final List<String> companyRows;

    public DashboardSummary(int totalStudents, int totalCompanies, int totalApplications,
                            int totalSelected, double placementRate, List<String> companyRows) {
        this.totalStudents = totalStudents;
        this.totalCompanies = totalCompanies;
        this.totalApplications = totalApplications;
        this.totalSelected = totalSelected;
        this.placementRate = placementRate;
        this.companyRows = companyRows;
    }

    public int getTotalStudents() { return totalStudents; }
    public int getTotalCompanies() { return totalCompanies; }
    public int getTotalApplications() { return totalApplications; }
    public int getTotalSelected() { return totalSelected; }
    public double getPlacementRate() { return placementRate; }
    public List<String> getCompanyRows() { return companyRows; }
}
