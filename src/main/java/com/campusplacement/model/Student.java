package com.campusplacement.model;

public class Student {
    private int studentId;
    private String name, email, branch;
    private double cgpa, tenthPercentage, twelfthPercentage;
    private int backlogs;

    public Student() {}
    public Student(String name,String email,String branch,double cgpa,double tenth,double twelfth,int backlogs){
        this.name=name; this.email=email; this.branch=branch; this.cgpa=cgpa;
        this.tenthPercentage=tenth; this.twelfthPercentage=twelfth; this.backlogs=backlogs;
    }
    public Student(int id,String name,String email,String branch,double cgpa,double tenth,double twelfth,int backlogs){
        this(name,email,branch,cgpa,tenth,twelfth,backlogs); this.studentId=id;
    }
    public int getStudentId(){return studentId;}
    public String getName(){return name;}
    public String getEmail(){return email;}
    public String getBranch(){return branch;}
    public double getCgpa(){return cgpa;}
    public double getTenthPercentage(){return tenthPercentage;}
    public double getTwelfthPercentage(){return twelfthPercentage;}
    public int getBacklogs(){return backlogs;}
    @Override public String toString(){
        return String.format("%d | %-18s | %-24s | %-5s | CGPA %.2f | 10th %.1f%% | 12th %.1f%% | Backlogs %d",
            studentId,name,email,branch,cgpa,tenthPercentage,twelfthPercentage,backlogs);
    }
}
