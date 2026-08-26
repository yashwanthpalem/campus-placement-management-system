package com.campusplacement.service;

import com.campusplacement.model.Company;
import com.campusplacement.model.EligibilityResult;
import com.campusplacement.model.Student;
import java.util.ArrayList;
import java.util.List;

public class EligibilityService {
    public EligibilityResult check(Student student, Company company) {
        List<String> reasons = new ArrayList<>();

        if (student.getCgpa() < company.getMinCgpa())
            reasons.add(String.format("CGPA %.2f is below %.2f", student.getCgpa(), company.getMinCgpa()));

        if (student.getBacklogs() > company.getMaxBacklogs())
            reasons.add(String.format("Backlogs %d exceed allowed %d", student.getBacklogs(), company.getMaxBacklogs()));

        if (student.getTenthPercentage() < company.getMinTenth())
            reasons.add(String.format("10th %.1f%% is below %.1f%%", student.getTenthPercentage(), company.getMinTenth()));

        if (student.getTwelfthPercentage() < company.getMinTwelfth())
            reasons.add(String.format("12th %.1f%% is below %.1f%%", student.getTwelfthPercentage(), company.getMinTwelfth()));

        if (!branchAllowed(student.getBranch(), company.getEligibleBranches()))
            reasons.add("Branch " + student.getBranch() + " is not eligible");

        return new EligibilityResult(reasons.isEmpty(), reasons);
    }

    private boolean branchAllowed(String studentBranch, String allowedBranches) {
        for (String branch : allowedBranches.split(",")) {
            if (studentBranch.equalsIgnoreCase(branch.trim())) return true;
        }
        return false;
    }
}
