   package gui;

import database.DatabaseConnection;
import model.Student;
import service.AttendanceManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

public class MainFrame extends JFrame {
    private final AttendanceManager manager = new AttendanceManager();
    private final DefaultTableModel studentsModel = tableModel("Student ID", "Student Name");
    private final DefaultTableModel attendanceModel = tableModel("Student ID", "Student Name", "Date", "Status");
    private final DefaultTableModel monthlyModel = tableModel("Student ID", "Student Name", "Present", "Absent", "Attendance %");
    private final JTable studentsTable = new JTable(studentsModel);
    private final JTable attendanceTable = new JTable(attendanceModel);
    private final JTable monthlyTable = new JTable(monthlyModel);
    private final JTextField idField = new JTextField(15);
    private final JTextField nameField = new JTextField(15);
    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 12);
    private final JTextField monthField = new JTextField(YearMonth.now().toString(), 10);
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"Present", "Absent"});
    private final JComboBox<StudentChoice> studentBox = new JComboBox<>();
    private JLabel totalValue, presentValue, absentValue, percentageValue;

    public MainFrame() {
        super("Student Attendance Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) { }

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", dashboardPanel());
        tabs.addTab("Add Student", addStudentPanel());
        tabs.addTab("View Students", viewStudentsPanel());
        tabs.addTab("Mark Attendance", markAttendancePanel());
        tabs.addTab("Attendance Records", recordsPanel());
        tabs.addTab("Monthly Reports", monthlyReportsPanel());
        add(tabs);
        refreshStudents(); refreshAttendance(); refreshDashboard();
        setVisible(true);
    }

    private static DefaultTableModel tableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }
    private JPanel dashboardPanel() {
        JPanel page = new JPanel(new BorderLayout(18, 18));
        page.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        page.setBackground(new Color(245, 247, 251));
        JLabel heading = new JLabel("Student Attendance Dashboard");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 26));
        heading.setForeground(new Color(35, 48, 70));
        JLabel subtitle = new JLabel("Overview of student attendance and today's activity");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(105, 116, 133));
        JPanel top = new JPanel(new GridLayout(2, 1, 0, 5)); top.setOpaque(false);
        top.add(heading); top.add(subtitle); page.add(top, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(2, 2, 18, 18)); cards.setOpaque(false);
        totalValue = addCard(cards, "TOTAL STUDENTS", new Color(48, 105, 180));
        presentValue = addCard(cards, "PRESENT TODAY", new Color(35, 145, 105));
        absentValue = addCard(cards, "ABSENT TODAY", new Color(205, 105, 70));
        percentageValue = addCard(cards, "OVERALL ATTENDANCE", new Color(115, 85, 175));
        page.add(cards, BorderLayout.CENTER);
        JButton refresh = new JButton("Refresh Dashboard");
        refresh.setFont(new Font("Segoe UI", Font.BOLD, 14));
        refresh.addActionListener(e -> refreshDashboard());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT)); bottom.setOpaque(false); bottom.add(refresh);
        page.add(bottom, BorderLayout.SOUTH);
        return page;
    }
private JLabel addCard(JPanel parent, String title, Color color) {
        JPanel card = new JPanel(new BorderLayout(8, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(225, 230, 238)), BorderFactory.createEmptyBorder(22, 24, 22, 24)));
        JLabel name = new JLabel(title); name.setFont(new Font("Segoe UI", Font.BOLD, 14)); name.setForeground(new Color(100, 110, 125));
        JLabel value = new JLabel("0"); value.setFont(new Font("Segoe UI", Font.BOLD, 36)); value.setForeground(color);
        card.add(name, BorderLayout.NORTH); card.add(value, BorderLayout.CENTER); parent.add(card); return value;
    }

    private JPanel addStudentPanel() {
        JPanel p = formPanel(); GridBagConstraints c = constraints();
        addField(p, c, 0, "Student ID:", idField); addField(p, c, 1, "Student Name:", nameField);
        JButton save = new JButton("Save Student"); c.gridx = 1; c.gridy = 2; p.add(save, c); save.addActionListener(e -> saveStudent());
        return p;
    }

    private JPanel viewStudentsPanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8)); p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JButton refresh = new JButton("Refresh Students"); refresh.addActionListener(e -> refreshStudents());
        p.add(refresh, BorderLayout.NORTH); p.add(new JScrollPane(studentsTable), BorderLayout.CENTER); styleTable(studentsTable); return p;
    }
    private JPanel markAttendancePanel() {
        JPanel p = formPanel(); GridBagConstraints c = constraints();
        addField(p, c, 0, "Student:", studentBox); addField(p, c, 1, "Date (YYYY-MM-DD):", dateField); addField(p, c, 2, "Status:", statusBox);
        JButton save = new JButton("Save Attendance"); c.gridx = 1; c.gridy = 3; p.add(save, c); save.addActionListener(e -> saveAttendance()); return p;
    }

    private JPanel recordsPanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8)); p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JButton refresh = new JButton("Refresh Records"); refresh.addActionListener(e -> refreshAttendance());
        p.add(refresh, BorderLayout.NORTH); p.add(new JScrollPane(attendanceTable), BorderLayout.CENTER); styleTable(attendanceTable); return p;
    }

    private JPanel monthlyReportsPanel() {
        JPanel p = new JPanel(new BorderLayout(12, 12)); p.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        controls.add(new JLabel("Month (YYYY-MM):")); controls.add(monthField);
        JButton view = new JButton("View Monthly Report"); view.addActionListener(e -> loadMonthlyReport()); controls.add(view);
        JButton generate = new JButton("Generate Monthly Report (CSV)"); generate.addActionListener(e -> exportMonthlyReport()); controls.add(generate);
        p.add(controls, BorderLayout.NORTH); p.add(new JScrollPane(monthlyTable), BorderLayout.CENTER); styleTable(monthlyTable);
        JLabel note = new JLabel("Monthly attendance summary for each student. Generate CSV to save and open the report in Excel.");
        note.setForeground(new Color(95, 105, 120)); p.add(note, BorderLayout.SOUTH); return p;
    }

    private JPanel formPanel() {
        JPanel p = new JPanel(new GridBagLayout()); p.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30)); return p;
    }
    private GridBagConstraints constraints() { GridBagConstraints c = new GridBagConstraints(); c.insets = new Insets(10, 10, 10, 10); c.anchor = GridBagConstraints.WEST; return c; }
    private void addField(JPanel p, GridBagConstraints c, int row, String label, Component field) {
        c.gridx = 0; c.gridy = row; p.add(new JLabel(label), c); c.gridx = 1; p.add(field, c);
    }
    private void styleTable(JTable table) { table.setRowHeight(26); table.setFont(new Font("Segoe UI", Font.PLAIN, 13)); table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13)); }

    private void saveStudent() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            String name = nameField.getText().trim();
            if (name.isEmpty()) throw new IllegalArgumentException("Enter student name.");
            manager.addStudent(new Student(id, name));
            JOptionPane.showMessageDialog(this, "Student added successfully.");
            idField.setText(""); nameField.setText(""); refreshStudents(); refreshDashboard();
        } catch (NumberFormatException ex) { showError("Student ID must be a number."); }
        catch (Exception ex) { showError(ex.getMessage()); }
    }

    private void refreshStudents() {
        try {
            studentsModel.setRowCount(0); studentBox.removeAllItems();
            for (Student s : manager.getAllStudents()) {
                studentsModel.addRow(new Object[]{s.getId(), s.getName()}); studentBox.addItem(new StudentChoice(s.getId(), s.getName()));
            }
        } catch (Exception ex) { showError("Could not load students: " + ex.getMessage()); }
    }
private void saveAttendance() {
        StudentChoice choice = (StudentChoice) studentBox.getSelectedItem();
        if (choice == null) { showError("Please add a student first."); return; }
        try {
            manager.markAttendance(choice.id, LocalDate.parse(dateField.getText().trim()), (String) statusBox.getSelectedItem());
            JOptionPane.showMessageDialog(this, "Attendance saved successfully."); refreshAttendance(); refreshDashboard();
        } catch (DateTimeParseException ex) { showError("Enter date in YYYY-MM-DD format."); }
        catch (Exception ex) { showError("Attendance error: " + ex.getMessage()); }
    }

    private void refreshAttendance() {
        attendanceModel.setRowCount(0);
        String sql = "SELECT s.id,s.name,a.attendance_date,a.status FROM attendance a JOIN students s ON s.id=a.student_id ORDER BY a.attendance_date DESC,s.id";
        try (Connection con = DatabaseConnection.getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) attendanceModel.addRow(new Object[]{rs.getInt("id"), rs.getString("name"), rs.getString("attendance_date"), rs.getString("status")});
        } catch (SQLException ex) { showError("Could not load attendance: " + ex.getMessage()); }
    }
    private void refreshDashboard() {
        String today = LocalDate.now().toString();
        try (Connection con = DatabaseConnection.getConnection()) {
            int total = count(con, "SELECT COUNT(*) FROM students", null);
            int present = count(con, "SELECT COUNT(*) FROM attendance WHERE attendance_date=? AND status='Present'", today);
            int absent = count(con, "SELECT COUNT(*) FROM attendance WHERE attendance_date=? AND status='Absent'", today);
            int allMarked = count(con, "SELECT COUNT(*) FROM attendance", null);
            int allPresent = count(con, "SELECT COUNT(*) FROM attendance WHERE status='Present'", null);
            double pct = allMarked == 0 ? 0.0 : (allPresent * 100.0 / allMarked);
            totalValue.setText(String.valueOf(total)); presentValue.setText(String.valueOf(present)); absentValue.setText(String.valueOf(absent)); percentageValue.setText(String.format("%.1f%%", pct));
        } catch (SQLException ex) { showError("Dashboard error: " + ex.getMessage()); }
    }
 private int count(Connection con, String sql, String parameter) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) { if (parameter != null) ps.setString(1, parameter); try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; } }
    }

    private void loadMonthlyReport() {
        YearMonth month;
        try { month = YearMonth.parse(monthField.getText().trim()); }
        catch (DateTimeParseException ex) { showError("Enter month in YYYY-MM format, for example 2026-12."); return; }
        monthlyModel.setRowCount(0);
        String start = month.atDay(1).toString(), end = month.plusMonths(1).atDay(1).toString();
        String sql = "SELECT s.id,s.name, SUM(CASE WHEN a.status='Present' THEN 1 ELSE 0 END) present, SUM(CASE WHEN a.status='Absent' THEN 1 ELSE 0 END) absent, COUNT(a.id) total FROM students s LEFT JOIN attendance a ON a.student_id=s.id AND a.attendance_date>=? AND a.attendance_date<? GROUP BY s.id,s.name ORDER BY s.id";
        try (Connection con = DatabaseConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, start); ps.setString(2, end);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) { int present = rs.getInt("present"), total = rs.getInt("total"); double pct = total == 0 ? 0 : present * 100.0 / total;
                    monthlyModel.addRow(new Object[]{rs.getInt("id"), rs.getString("name"), present, rs.getInt("absent"), String.format("%.1f%%", pct)}); }
            }
        } catch (SQLException ex) { showError("Could not generate monthly summary: " + ex.getMessage()); }
    }
    private void exportMonthlyReport() {
        loadMonthlyReport(); if (monthlyModel.getRowCount() == 0) { showError("There are no students to include in this report."); return; }
        JFileChooser chooser = new JFileChooser(); chooser.setSelectedFile(new File("Monthly_Attendance_" + monthField.getText().trim() + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (PrintWriter out = new PrintWriter(chooser.getSelectedFile(), "UTF-8")) {
            out.println("Student ID,Student Name,Present,Absent,Attendance Percentage");
            for (int r = 0; r < monthlyModel.getRowCount(); r++) {
                out.println(monthlyModel.getValueAt(r,0) + ",\"" + String.valueOf(monthlyModel.getValueAt(r,1)).replace("\"", "\"\"") + "\"," + monthlyModel.getValueAt(r,2) + "," + monthlyModel.getValueAt(r,3) + "," + monthlyModel.getValueAt(r,4));
            }
            JOptionPane.showMessageDialog(this, "Monthly report saved successfully.");
        } catch (Exception ex) { showError("Could not save report: " + ex.getMessage()); }
    }

    private void showError(String message) { JOptionPane.showMessageDialog(this, message, "Student Attendance Tracker", JOptionPane.ERROR_MESSAGE); }

    private static class StudentChoice {
        final int id; final String name;
        StudentChoice(int id, String name) { this.id = id; this.name = name; }
        @Override public String toString() { return id + " - " + name; }
    }
}
