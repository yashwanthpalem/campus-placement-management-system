package com.campusplacement.dao;

import com.campusplacement.model.DashboardSummary;
import com.campusplacement.util.DBConnection;
import java.sql.*;
import java.util.*;

public class ApplicationDAO {
    public boolean exists(int sid, int cid) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(
                "SELECT 1 FROM applications WHERE student_id=? AND company_id=?")) {
            p.setInt(1, sid); p.setInt(2, cid);
            try (ResultSet r = p.executeQuery()) { return r.next(); }
        }
    }

    public void apply(int sid, int cid) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(
                "INSERT INTO applications(student_id,company_id,status,applied_on) VALUES(?,?, 'APPLIED', CURDATE())")) {
            p.setInt(1, sid); p.setInt(2, cid); p.executeUpdate();
        }
    }

    public void updateStatus(int id, String status) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(
                "UPDATE applications SET status=? WHERE application_id=?")) {
            p.setString(1, status); p.setInt(2, id);
            if (p.executeUpdate() == 0) throw new IllegalArgumentException("Application not found.");
        }
    }

    public List<String> findAll() throws SQLException {
        List<String> x = new ArrayList<>();
        String q = "SELECT a.application_id,s.name,c.company_name,c.role,a.status,a.applied_on " +
                   "FROM applications a JOIN students s ON a.student_id=s.student_id " +
                   "JOIN companies c ON a.company_id=c.company_id ORDER BY a.application_id";
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(q); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                x.add(String.format("%-3d | %-18s | %-12s | %-28s | %-11s | %s",
                        r.getInt("application_id"), r.getString("name"), r.getString("company_name"),
                        r.getString("role"), r.getString("status"), r.getDate("applied_on")));
            }
        }
        return x;
    }

    public DashboardSummary dashboard(int totalStudents, int totalCompanies) throws SQLException {
        int totalApplications = 0;
        int totalSelected = 0;
        String countSql = "SELECT COUNT(*) total, SUM(CASE WHEN status='SELECTED' THEN 1 ELSE 0 END) selected FROM applications";
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(countSql); ResultSet r = p.executeQuery()) {
            if (r.next()) {
                totalApplications = r.getInt("total");
                totalSelected = r.getInt("selected");
            }
        }

        double placementRate = totalStudents == 0 ? 0.0 : (totalSelected * 100.0 / totalStudents);
        List<String> rows = new ArrayList<>();
        String q = "SELECT c.company_name, COUNT(a.application_id) applicants, " +
                   "SUM(CASE WHEN a.status='SHORTLISTED' THEN 1 ELSE 0 END) shortlisted, " +
                   "SUM(CASE WHEN a.status='SELECTED' THEN 1 ELSE 0 END) selected " +
                   "FROM companies c LEFT JOIN applications a ON c.company_id=a.company_id " +
                   "GROUP BY c.company_id,c.company_name ORDER BY applicants DESC,c.company_name";
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(q); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                rows.add(String.format("%-16s | %10d | %12d | %8d",
                        r.getString("company_name"), r.getInt("applicants"),
                        r.getInt("shortlisted"), r.getInt("selected")));
            }
        }
        return new DashboardSummary(totalStudents, totalCompanies, totalApplications,
                totalSelected, placementRate, rows);
    }
}
