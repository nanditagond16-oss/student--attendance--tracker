package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:attendance.db";

    public static Connection getConnection() throws SQLException {

        Connection connection = DriverManager.getConnection(URL);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }

        return connection;
    }

    public static void initializeDatabase() throws SQLException {

        String studentTable =
                "CREATE TABLE IF NOT EXISTS students (" +
                "id INTEGER PRIMARY KEY, " +
                "name TEXT NOT NULL)";

        String attendanceTable =
                "CREATE TABLE IF NOT EXISTS attendance (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "student_id INTEGER NOT NULL, " +
                "attendance_date TEXT NOT NULL, " +
                "status TEXT NOT NULL CHECK(status IN ('Present','Absent')), " +
                "UNIQUE(student_id, attendance_date), " +
                "FOREIGN KEY(student_id) REFERENCES students(id) ON DELETE CASCADE)";

        String adminTable =
                "CREATE TABLE IF NOT EXISTS admins (" +
                "username TEXT PRIMARY KEY, " +
                "password TEXT NOT NULL)";

        try (Connection con = getConnection();
             Statement stmt = con.createStatement()) {

            stmt.execute(studentTable);
            stmt.execute(attendanceTable);
            stmt.execute(adminTable);

            stmt.executeUpdate(
                    "INSERT OR IGNORE INTO admins(username,password) " +
                    "VALUES('admin','admin123')"
            );
        }
    }
}