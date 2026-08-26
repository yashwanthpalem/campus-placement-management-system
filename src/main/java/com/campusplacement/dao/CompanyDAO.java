package com.campusplacement.dao;

import com.campusplacement.model.Company;
import com.campusplacement.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CompanyDAO {
    public void add(Company c) throws SQLException {
        String sql = "INSERT INTO companies(company_name,role,min_cgpa,max_backlogs,min_tenth,min_twelfth,eligible_branches) VALUES(?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getCompanyName());
            ps.setString(2, c.getRole());
            ps.setDouble(3, c.getMinCgpa());
            ps.setInt(4, c.getMaxBacklogs());
            ps.setDouble(5, c.getMinTenth());
            ps.setDouble(6, c.getMinTwelfth());
            ps.setString(7, c.getEligibleBranches());
            ps.executeUpdate();
        }
    }

    public List<Company> findAll() throws SQLException {
        List<Company> list = new ArrayList<>();
        String sql = "SELECT * FROM companies ORDER BY company_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Company(
                        rs.getInt("company_id"), rs.getString("company_name"),
                        rs.getString("role"), rs.getDouble("min_cgpa"),
                        rs.getInt("max_backlogs"), rs.getDouble("min_tenth"),
                        rs.getDouble("min_twelfth"), rs.getString("eligible_branches")));
            }
        }
        return list;
    }

    public Company findById(int id) throws SQLException {
        String sql = "SELECT * FROM companies WHERE company_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Company(
                        rs.getInt("company_id"), rs.getString("company_name"),
                        rs.getString("role"), rs.getDouble("min_cgpa"),
                        rs.getInt("max_backlogs"), rs.getDouble("min_tenth"),
                        rs.getDouble("min_twelfth"), rs.getString("eligible_branches"));
            }
        }
    }
}
