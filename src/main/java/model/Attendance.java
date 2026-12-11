package model;

import java.time.LocalDate;

public class Attendance {

    private int studentId;
    private LocalDate date;
    private String status;

    public Attendance(int studentId, LocalDate date,
                      String status) {

        if (studentId <= 0 || date == null) {
            throw new IllegalArgumentException(
                "Invalid attendance details."
            );
        }

        if (!"Present".equals(status) &&
            !"Absent".equals(status)) {

            throw new IllegalArgumentException(
                "Status must be Present or Absent."
            );
        }

        this.studentId = studentId;
        this.date = date;
        this.status = status;
    }

    public int getStudentId() {
        return studentId;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }
}