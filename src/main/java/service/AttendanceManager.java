package service;

import model.Student;
import model.Attendance;

import database.DatabaseConnection;

import exception.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AttendanceManager implements AttendanceOperations {

    @Override
    public void addStudent(Student student) throws Exception {

        String sql = "INSERT INTO students(id,name) VALUES(?,?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, student.getId());
            ps.setString(2, student.getName());

            ps.executeUpdate();

        } catch (SQLException e) {

            if (e.getMessage() != null &&
                    e.getMessage().contains("UNIQUE")) {

                throw new DuplicateStudentException(
                        "Student ID already exists!"
                );
            }

            throw e;
        }
    }

    @Override
    public void updateStudent(int id, String name) throws Exception {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Student name cannot be empty."
            );
        }

        String sql = "UPDATE students SET name=? WHERE id=?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name.trim());
            ps.setInt(2, id);

            if (ps.executeUpdate() == 0) {
                throw new StudentNotFoundException(
                        "Student not found!"
                );
            }
        }
    }

    @Override
    public void deleteStudent(int id) throws Exception {

        String sql = "DELETE FROM students WHERE id=?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new StudentNotFoundException(
                        "Student not found!"
                );
            }
        }
    }

    @Override
    public Student findStudent(int id)
            throws StudentNotFoundException {

        String sql = "SELECT * FROM students WHERE id=?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Student(
                            rs.getInt("id"),
                            rs.getString("name")
                    );
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        throw new StudentNotFoundException(
                "Student with ID " + id + " not found!"
        );
    }

    @Override
    public void markAttendance(int id, LocalDate date,
                               String status) throws Exception {

        if (date == null || date.isAfter(LocalDate.now())) {

            throw new InvalidAttendanceException(
                    "Invalid attendance date."
            );
        }

        if (!"Present".equals(status) &&
                !"Absent".equals(status)) {

            throw new InvalidAttendanceException(
                    "Choose Present or Absent."
            );
        }

        findStudent(id);

        String sql =
                "INSERT INTO attendance " +
                "(student_id,attendance_date,status) VALUES(?,?,?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setString(2, date.toString());
            ps.setString(3, status);

            ps.executeUpdate();

        } catch (SQLException e) {

            if (e.getMessage() != null &&
                    e.getMessage().contains("UNIQUE")) {

                throw new InvalidAttendanceException(
                        "Attendance already marked for this date!"
                );
            }

            throw e;
        }
    }

    @Override
    public List<Student> getAllStudents() throws Exception {

        List<Student> students = new ArrayList<>();

        String sql = "SELECT * FROM students ORDER BY id";

        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                students.add(new Student(
                        rs.getInt("id"),
                        rs.getString("name")
                ));
            }
        }

        return students;
    }

    @Override
    public List<Attendance> getAttendanceByDate(
            LocalDate date) throws Exception {

        List<Attendance> records = new ArrayList<>();

        String sql =
                "SELECT * FROM attendance WHERE attendance_date=?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, date.toString());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    records.add(new Attendance(
                            rs.getInt("student_id"),
                            LocalDate.parse(
                                    rs.getString("attendance_date")
                            ),
                            rs.getString("status")
                    ));
                }
            }
        }

        return records;
    }

    @Override
    public boolean login(String username, String password)
            throws Exception {

        String sql =
                "SELECT * FROM admins WHERE username=? AND password=?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}