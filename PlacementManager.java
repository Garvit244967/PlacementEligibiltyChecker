
import java.io.PrintWriter;
import java.sql.*;
import java.util.ArrayList;
import java.util.Comparator;

public class PlacementManager implements AutoCloseable {

    private final Connection con;
    private final ArrayList<Student> students = new ArrayList<>();

    public PlacementManager() throws SQLException {
        String url = System.getenv().getOrDefault(
                "DB_URL",
                "jdbc:mysql://localhost:3306/placement_tracker"
        );

        String user = System.getenv().getOrDefault("DB_USER", "root");
        String password = System.getenv("DB_PASSWORD");

        if (password == null) {
            throw new SQLException(
                "Set the DB_PASSWORD environment variable first."
            );
        }

        con = DriverManager.getConnection(url, user, password);
        loadStudents();

        System.out.println("MySQL connected successfully!");
    }

    public void loadStudents() throws SQLException {
        students.clear();

        String sql = "SELECT * FROM students";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                students.add(new Student(
                    rs.getString("name"),
                    rs.getInt("roll_no"),
                    rs.getDouble("cgpa"),
                    rs.getInt("backlogs")
                ));
            }
        }
    }

    public void addStudent(Student s) throws SQLException {
        String sql = """
            INSERT INTO students
            (roll_no, name, cgpa, backlogs)
            VALUES (?, ?, ?, ?)
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, s.getRollNo());
            ps.setString(2, s.getName());
            ps.setDouble(3, s.getCgpa());
            ps.setInt(4, s.getBacklogs());
            ps.executeUpdate();
        }

        students.add(s);
        System.out.println("Student registered successfully!");
    }

    public void displayStudents() {
        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        System.out.printf("%-12s %-22s %-10s %-10s%n",
                "Roll No", "Name", "CGPA", "Backlogs");

        for (Student s : students) {
            s.display();
        }
    }

    public void addCompany(Company c) throws SQLException {
        String sql = """
            INSERT INTO companies
            (name, min_cgpa, max_backlogs)
            VALUES (?, ?, ?)
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setDouble(2, c.getMinCgpa());
            ps.setInt(3, c.getMaxBacklogs());
            ps.executeUpdate();
        }

        System.out.println("Company added successfully!");
    }

    public Company findCompany(String name) throws SQLException {
        String sql = """
            SELECT * FROM companies WHERE name = ?
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Company(
                        rs.getString("name"),
                        rs.getDouble("min_cgpa"),
                        rs.getInt("max_backlogs")
                    );
                }
            }
        }

        return null;
    }

    public Student findStudent(int rollNo) {
        for (Student s : students) {
            if (s.getRollNo() == rollNo) {
                return s;
            }
        }
        return null;
    }

    public void displayCompanies() throws SQLException {
        String sql = "SELECT * FROM companies";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\nCOMPANY ELIGIBILITY CRITERIA");
            System.out.printf("%-25s %-15s %-15s%n",
                    "Company", "Minimum CGPA", "Max Backlogs");

            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.printf("%-25s %-15.2f %-15d%n",
                        rs.getString("name"),
                        rs.getDouble("min_cgpa"),
                        rs.getInt("max_backlogs"));
            }

            if (!found) {
                System.out.println("No companies registered.");
            }
        }
    }

    public boolean isEligible(Student s, Company c) {
        return s.getCgpa() >= c.getMinCgpa()
                && s.getBacklogs() <= c.getMaxBacklogs();
    }

    public void displayEligible(String companyName)
            throws SQLException {

        Company c = findCompany(companyName);

        if (c == null) {
            System.out.println("Company not found!");
            return;
        }

        System.out.println("\nEligible students for " + c.getName());

        boolean found = false;

        for (Student s : students) {
            if (isEligible(s, c)) {
                s.display();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No eligible students found.");
        }
    }

    public void rankStudents() {
        if (students.isEmpty()) {
            System.out.println("No students available.");
            return;
        }

        ArrayList<Student> ranked = new ArrayList<>(students);

        ranked.sort(
            Comparator.comparingDouble(Student::getCgpa).reversed()
        );

        System.out.println("\nSTUDENT RANKINGS");

        int rank = 1;

        for (Student s : ranked) {
            System.out.print("Rank " + rank++ + " | ");
            s.display();
        }
    }

    public void exportReport(String companyName)
            throws SQLException {

        Company c = findCompany(companyName);

        if (c == null) {
            System.out.println("Company not found!");
            return;
        }

        String fileName = companyName.replaceAll(
                "[^a-zA-Z0-9._-]", "_"
        ) + "_Report.txt";

        try (PrintWriter pw = new PrintWriter(fileName)) {

            pw.println("PLACEMENT ELIGIBILITY REPORT");
            pw.println("Company: " + c.getName());
            pw.println("--------------------------------");

            pw.printf("%-12s %-22s %-10s %-10s%n",
                    "Roll No", "Name", "CGPA", "Backlogs");

            boolean found = false;

            for (Student s : students) {
                if (isEligible(s, c)) {
                    pw.printf("%-12d %-22s %-10.2f %-10d%n",
                            s.getRollNo(),
                            s.getName(),
                            s.getCgpa(),
                            s.getBacklogs());

                    found = true;
                }
            }

            if (!found) {
                pw.println("No eligible students found.");
            }

            System.out.println("Report exported: " + fileName);

        } catch (java.io.IOException e) {
            System.out.println("Report export failed: " + e.getMessage());
        }
    }

public ArrayList<Student> getStudents() {
    return new ArrayList<>(students);
}

public ArrayList<Company> getCompanies() throws SQLException {
    ArrayList<Company> companies = new ArrayList<>();

    String sql = "SELECT * FROM companies";

    try (Statement st = con.createStatement();
         ResultSet rs = st.executeQuery(sql)) {

        while (rs.next()) {
            companies.add(new Company(
                rs.getString("name"),
                rs.getDouble("min_cgpa"),
                rs.getInt("max_backlogs")
            ));
        }
    }

    return companies;
}

public ArrayList<Student> getEligibleStudents(String companyName)
        throws SQLException {

    Company company = findCompany(companyName);
    ArrayList<Student> eligible = new ArrayList<>();

    if (company == null) {
        return eligible;
    }

    for (Student student : students) {
        if (isEligible(student, company)) {
            eligible.add(student);
        }
    }

    return eligible;
}


    @Override
    public void close() throws SQLException {
        if (con != null && !con.isClosed()) {
            con.close();
        }
    }
}
