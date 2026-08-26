package com.campusplacement.dao;

import com.campusplacement.model.Student;
import com.campusplacement.util.DBConnection;
import java.sql.*;
import java.util.*;

public class StudentDAO {
    public void add(Student s)throws SQLException{
        String q="INSERT INTO students(name,email,branch,cgpa,tenth_percentage,twelfth_percentage,backlogs) VALUES(?,?,?,?,?,?,?)";
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(q)){
            p.setString(1,s.getName());p.setString(2,s.getEmail());p.setString(3,s.getBranch());
            p.setDouble(4,s.getCgpa());p.setDouble(5,s.getTenthPercentage());p.setDouble(6,s.getTwelfthPercentage());
            p.setInt(7,s.getBacklogs());p.executeUpdate();
        }
    }
    public void update(Student s)throws SQLException{
        String q="UPDATE students SET name=?,email=?,branch=?,cgpa=?,tenth_percentage=?,twelfth_percentage=?,backlogs=? WHERE student_id=?";
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(q)){
            p.setString(1,s.getName());p.setString(2,s.getEmail());p.setString(3,s.getBranch());p.setDouble(4,s.getCgpa());
            p.setDouble(5,s.getTenthPercentage());p.setDouble(6,s.getTwelfthPercentage());p.setInt(7,s.getBacklogs());
            p.setInt(8,s.getStudentId());p.executeUpdate();
        }
    }
    public void delete(int id)throws SQLException{
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM students WHERE student_id=?")){
            p.setInt(1,id);p.executeUpdate();
        }
    }
    public boolean emailExists(String email, int excludeStudentId) throws SQLException {
        String sql = "SELECT 1 FROM students WHERE LOWER(email)=LOWER(?) AND student_id<>?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, email);
            p.setInt(2, excludeStudentId);
            try (ResultSet r = p.executeQuery()) {
                return r.next();
            }
        }
    }

    public List<Student> findAll()throws SQLException{return query("SELECT * FROM students ORDER BY student_id",null);}
    public Student findById(int id)throws SQLException{
        List<Student> x=query("SELECT * FROM students WHERE student_id=?",id);return x.isEmpty()?null:x.get(0);
    }
    public List<Student> search(String k)throws SQLException{
        String q="SELECT * FROM students WHERE name LIKE ? OR email LIKE ? OR branch LIKE ? ORDER BY student_id";
        String p="%"+k+"%";
        try(Connection c=DBConnection.getConnection();PreparedStatement s=c.prepareStatement(q)){
            s.setString(1,p);s.setString(2,p);s.setString(3,p);
            try(ResultSet r=s.executeQuery()){return map(r);}
        }
    }
    private List<Student> query(String q,Integer id)throws SQLException{
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(q)){
            if(id!=null)p.setInt(1,id);
            try(ResultSet r=p.executeQuery()){return map(r);}
        }
    }
    private List<Student> map(ResultSet r)throws SQLException{
        List<Student> x=new ArrayList<>();
        while(r.next())x.add(new Student(r.getInt("student_id"),r.getString("name"),r.getString("email"),
            r.getString("branch"),r.getDouble("cgpa"),r.getDouble("tenth_percentage"),
            r.getDouble("twelfth_percentage"),r.getInt("backlogs")));
        return x;
    }
}
