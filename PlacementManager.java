import java.io.PrintWriter;
import java.sql.*;
import java.util.ArrayList;
import java.util.Comparator;

public class PlacementManager implements AutoCloseable {
    private final Connection con;
    public final ArrayList<Student> students = new ArrayList<>();

    public PlacementManager() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/placement_tracker";
        String user = "root";
        String password = "YourNewPassword123!"; // Change this.

        con = DriverManager.getConnection(url, user, password);
        System.out.println("Database connected successfully!");
        loadStudents();
    }

    public void loadStudents() throws SQLException {
        students.clear();
        String sql = "SELECT roll_no, name, cgpa, backlogs FROM students";
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                students.add(new Student(
                        rs.getString("name"),
                        rs.getInt("roll_no"),
                        rs.getDouble("cgpa"),
                        rs.getInt("backlogs")));
            }
        }
    }

    public void addStudent(Student s) throws SQLException {
        String sql = "INSERT INTO students (roll_no, name, cgpa, backlogs) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, s.getRollNo());
            ps.setString(2, s.getName());
            ps.setDouble(3, s.getCgpa());
            ps.setInt(4, s.getBacklogs());
            ps.executeUpdate();
        }
        students.add(s);
        System.out.println("Student added successfully!");
    }

    public void displayStudents() {
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        System.out.println("\nRoll No | Name | CGPA | Backlogs");
        for (Student s : students) s.display();
    }

    public void addCompany(Company c) throws SQLException {
        String sql = "INSERT INTO companies (name, min_cgpa, max_backlogs) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setDouble(2, c.getMinCgpa());
            ps.setInt(3, c.getMaxBacklogs());
            ps.executeUpdate();
        }
        System.out.println("Company added successfully!");
    }

    public Company findCompany(String name) throws SQLException {
        String sql = "SELECT name, min_cgpa, max_backlogs FROM companies WHERE name = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Company(rs.getString("name"),
                            rs.getDouble("min_cgpa"),
                            rs.getInt("max_backlogs"));
                }
            }
        }
        return null;
    }

    public Student findStudent(int rollNo) {
        for (Student s : students) {
            if (s.getRollNo() == rollNo) return s;
        }
        return null;
    }

    public boolean isEligible(Student s, Company c) {
        return s.getCgpa() >= c.getMinCgpa()
                && s.getBacklogs() <= c.getMaxBacklogs();
    }

    public void displayEligible(String companyName) throws SQLException {
        Company c = findCompany(companyName);
        if (c == null) {
            System.out.println("Company not found!");
            return;
        }

        boolean found = false;
        System.out.println("\nEligible students for " + c.getName() + ":");
        for (Student s : students) {
            if (isEligible(s, c)) {
                s.display();
                found = true;
            }
        }
        if (!found) System.out.println("No eligible students found.");
    }

    public void rankStudents() {
        if (students.isEmpty()) {
            System.out.println("No students to rank.");
            return;
        }
        ArrayList<Student> ranked = new ArrayList<>(students);
        ranked.sort(Comparator.comparingDouble(Student::getCgpa).reversed());
        System.out.println("\nStudent rankings (highest CGPA first):");
        int rank = 1;
        for (Student s : ranked) {
            System.out.print("Rank " + rank++ + ": ");
            s.display();
        }
    }

    public void exportReport(String companyName) throws SQLException {
        Company c = findCompany(companyName);
        if (c == null) {
            System.out.println("Company not found!");
            return;
        }

        String safeName = companyName.replaceAll("[^a-zA-Z0-9._-]", "_");
        String fileName = safeName + "_Report.txt";

        try (PrintWriter pw = new PrintWriter(fileName)) {
            pw.println("PLACEMENT ELIGIBILITY REPORT");
            pw.println("Company: " + c.getName());
            pw.println("--------------------------------");
            pw.println("Roll No | Name | CGPA | Backlogs");

            boolean found = false;
            for (Student s : students) {
                if (isEligible(s, c)) {
                    pw.printf("%d | %s | %.2f | %d%n",
                            s.getRollNo(), s.getName(),
                            s.getCgpa(), s.getBacklogs());
                    found = true;
                }
            }
            if (!found) pw.println("No eligible students found.");
        } catch (java.io.IOException e) {
            System.out.println("Could not write report: " + e.getMessage());
            return;
        }
        System.out.println("Report exported: " + fileName);
    }

    @Override
    public void close() throws SQLException {
        if (con != null && !con.isClosed()) con.close();
    }
}
