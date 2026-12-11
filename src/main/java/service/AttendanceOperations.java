package service;

import model.Student;
import model.Attendance;

import java.time.LocalDate;
import java.util.List;

import exception.*;

public interface AttendanceOperations {

    void addStudent(Student student) throws Exception;

    void updateStudent(int id, String name) throws Exception;

    void deleteStudent(int id) throws Exception;

    Student findStudent(int id) throws StudentNotFoundException;

    void markAttendance(int id, LocalDate date,
                        String status) throws Exception;

    List<Student> getAllStudents() throws Exception;

    List<Attendance> getAttendanceByDate(LocalDate date)
            throws Exception;

    boolean login(String username, String password)
            throws Exception;
}