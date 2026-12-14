
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;

public class Dashboard extends JFrame {

    private final PlacementManager manager;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);

    private final Color navy = new Color(25, 35, 65);
    private final Color blue = new Color(55, 105, 210);
    private final Color background = new Color(245, 247, 251);

    private JTable studentTable;
    private JTable companyTable;
    private JTable eligibilityTable;
    private JTable rankingTable;

    private JComboBox<String> eligibilityCompany;
    private JComboBox<String> reportCompany;

    public Dashboard(PlacementManager manager) {
        this.manager = manager;

        setTitle("Placement Eligibility Checker");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        content.add(createOverview(), "Overview");
        content.add(createStudentsPanel(), "Students");
        content.add(createCompaniesPanel(), "Companies");
        content.add(createEligibilityPanel(), "Eligibility");
        content.add(createRankingPanel(), "Rankings");
        content.add(createReportsPanel(), "Reports");

        add(content, BorderLayout.CENTER);

        refreshData();
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(navy);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(25, 15, 20, 15));

        JLabel heading = new JLabel("<html>PLACEMENT<br>TRACKER</html>");
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("Arial", Font.BOLD, 23));
        heading.setBorder(BorderFactory.createEmptyBorder(10, 10, 35, 10));

        sidebar.add(heading);

        addNavButton(sidebar, "Dashboard", "Overview");
        addNavButton(sidebar, "Students", "Students");
        addNavButton(sidebar, "Companies", "Companies");
        addNavButton(sidebar, "Eligibility", "Eligibility");
        addNavButton(sidebar, "Rankings", "Rankings");
        addNavButton(sidebar, "Reports", "Reports");

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("MySQL Connected");
        footer.setForeground(new Color(160, 220, 180));
        footer.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        sidebar.add(footer);

        return sidebar;
    }

    private void addNavButton(JPanel sidebar, String text, String page) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(190, 45));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setFocusPainted(false);
        button.setForeground(Color.WHITE);
        button.setBackground(navy);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));

        button.addActionListener(e -> {
            refreshData();
            cardLayout.show(content, page);
        });

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(8));
    }

    private JPanel basePanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(background);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(navy);

        panel.add(heading, BorderLayout.NORTH);
        return panel;
    }

    private JPanel createOverview() {
        JPanel panel = basePanel("Dashboard Overview");

        JPanel cards = new JPanel(new GridLayout(1, 3, 15, 15));
        cards.setBackground(background);

        cards.add(createStatCard("Total Students", "0"));
        cards.add(createStatCard("Total Companies", "0"));
        cards.add(createStatCard("Highest CGPA", "0.00"));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(background);
        wrapper.add(cards, BorderLayout.NORTH);

        JLabel description = new JLabel(
            "<html><br><br><h2>Welcome to Placement Tracker</h2>"
            + "Manage student records, company criteria, eligibility "
            + "and placement reports from one place.</html>"
        );
        description.setFont(new Font("Arial", Font.PLAIN, 16));
        wrapper.add(description, BorderLayout.CENTER);

        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createStatCard(String title, String value) {
        JPanel card = new JPanel(new GridLayout(2, 1, 5, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 230, 240)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 15));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setName(title);
        valueLabel.setForeground(blue);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 29));

        card.add(titleLabel);
        card.add(valueLabel);

        return card;
    }

    private JPanel createStudentsPanel() {
        JPanel panel = basePanel("Student Management");

        studentTable = createTable(
            new String[]{"Roll No", "Name", "CGPA", "Backlogs"}
        );

        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        JButton addButton = new JButton("Add Student");
        addButton.addActionListener(e -> addStudent());

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshData());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addButton);
        buttons.add(refreshButton);

        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createCompaniesPanel() {
        JPanel panel = basePanel("Company Management");

        companyTable = createTable(
            new String[]{"Company", "Minimum CGPA", "Maximum Backlogs"}
        );

        panel.add(new JScrollPane(companyTable), BorderLayout.CENTER);

        JButton addButton = new JButton("Add Company");
        addButton.addActionListener(e -> addCompany());

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshData());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addButton);
        buttons.add(refreshButton);

        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createEligibilityPanel() {
        JPanel panel = basePanel("Placement Eligibility");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(background);

        eligibilityCompany = new JComboBox<>();
        JButton checkButton = new JButton("Check Eligibility");

        checkButton.addActionListener(e -> showEligibility());

        top.add(new JLabel("Select Company:"));
        top.add(eligibilityCompany);
        top.add(checkButton);

        eligibilityTable = createTable(
            new String[]{"Roll No", "Name", "CGPA", "Backlogs", "Result"}
        );

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(eligibilityTable), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createRankingPanel() {
        JPanel panel = basePanel("Student Rankings");

        rankingTable = createTable(
            new String[]{"Rank", "Roll No", "Name", "CGPA", "Backlogs"}
        );

        panel.add(new JScrollPane(rankingTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createReportsPanel() {
        JPanel panel = basePanel("Placement Reports");

        JPanel center = new JPanel(new FlowLayout(FlowLayout.LEFT));
        center.setBackground(background);

        reportCompany = new JComboBox<>();

        JButton exportButton = new JButton("Export Report");
        exportButton.addActionListener(e -> exportReport());

        center.add(new JLabel("Select Company:"));
        center.add(reportCompany);
        center.add(exportButton);

        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private JTable createTable(String[] columns) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        return table;
    }

    private void addStudent() {
        try {
            String name = JOptionPane.showInputDialog(
                this, "Enter student name:"
            );
            if (name == null || name.trim().isEmpty()) return;

            int roll = Integer.parseInt(
                JOptionPane.showInputDialog(this, "Enter roll number:")
            );

            double cgpa = Double.parseDouble(
                JOptionPane.showInputDialog(this, "Enter CGPA (0-10):")
            );

            int backlogs = Integer.parseInt(
                JOptionPane.showInputDialog(this, "Enter backlogs:")
            );

            if (roll <= 0 || cgpa < 0 || cgpa > 10 || backlogs < 0) {
                throw new IllegalArgumentException("Invalid student details.");
            }

            manager.addStudent(
                new Student(name.trim(), roll, cgpa, backlogs)
            );

            refreshData();
            JOptionPane.showMessageDialog(this, "Student added successfully!");

        } catch (NumberFormatException ex) {
            showError("Please enter valid numeric values.");
        } catch (SQLException | IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void addCompany() {
        try {
            String name = JOptionPane.showInputDialog(
                this, "Enter company name:"
            );
            if (name == null || name.trim().isEmpty()) return;

            if (manager.findCompany(name.trim()) != null) {
                showError("This company already exists.");
                return;
            }

            double cgpa = Double.parseDouble(
                JOptionPane.showInputDialog(this, "Minimum CGPA:")
            );

            int backlogs = Integer.parseInt(
                JOptionPane.showInputDialog(this, "Maximum backlogs:")
            );

            if (cgpa < 0 || cgpa > 10 || backlogs < 0) {
                throw new IllegalArgumentException("Invalid company criteria.");
            }

            manager.addCompany(new Company(name.trim(), cgpa, backlogs));

            refreshData();
            JOptionPane.showMessageDialog(this, "Company added successfully!");

        } catch (NumberFormatException ex) {
            showError("Please enter valid numeric values.");
        } catch (SQLException | IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void showEligibility() {
        String company = (String) eligibilityCompany.getSelectedItem();

        if (company == null) {
            showError("Please add a company first.");
            return;
        }

        try {
            ArrayList<Student> eligible =
                manager.getEligibleStudents(company);

            DefaultTableModel model =
                (DefaultTableModel) eligibilityTable.getModel();

            model.setRowCount(0);

            for (Student s : eligible) {
                model.addRow(new Object[]{
                    s.getRollNo(),
                    s.getName(),
                    s.getCgpa(),
                    s.getBacklogs(),
                    "ELIGIBLE"
                });
            }

            if (eligible.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this, "No eligible students found."
                );
            }

        } catch (SQLException ex) {
            showError(ex.getMessage());
        }
    }

    private void exportReport() {
        String company = (String) reportCompany.getSelectedItem();

        if (company == null) {
            showError("Please add a company first.");
            return;
        }

        try {
            manager.exportReport(company);

            String fileName = company.replaceAll(
                "[^a-zA-Z0-9._-]", "_"
            ) + "_Report.txt";

            JOptionPane.showMessageDialog(
                this,
                "Report exported as:\n" + fileName
            );

        } catch (SQLException ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshData() {
        try {
            ArrayList<Student> students = manager.getStudents();
            ArrayList<Company> companies = manager.getCompanies();

            updateStudentTable(students);
            updateCompanyTable(companies);
            updateRankingTable(students);
            updateCompanyDropdowns(companies);
            updateOverview(students, companies);

        } catch (SQLException ex) {
            showError("Unable to load dashboard data: " + ex.getMessage());
        }
    }

    private void updateStudentTable(ArrayList<Student> students) {
        DefaultTableModel model =
            (DefaultTableModel) studentTable.getModel();

        model.setRowCount(0);

        for (Student s : students) {
            model.addRow(new Object[]{
                s.getRollNo(), s.getName(), s.getCgpa(), s.getBacklogs()
            });
        }
    }

    private void updateCompanyTable(ArrayList<Company> companies) {
        DefaultTableModel model =
            (DefaultTableModel) companyTable.getModel();

        model.setRowCount(0);

        for (Company c : companies) {
            model.addRow(new Object[]{
                c.getName(), c.getMinCgpa(), c.getMaxBacklogs()
            });
        }
    }

    private void updateRankingTable(ArrayList<Student> students) {
        ArrayList<Student> ranked = new ArrayList<>(students);

        ranked.sort(
            Comparator.comparingDouble(Student::getCgpa).reversed()
        );

        DefaultTableModel model =
            (DefaultTableModel) rankingTable.getModel();

        model.setRowCount(0);

        int rank = 1;

        for (Student s : ranked) {
            model.addRow(new Object[]{
                rank++, s.getRollNo(), s.getName(),
                s.getCgpa(), s.getBacklogs()
            });
        }
    }

    private void updateCompanyDropdowns(ArrayList<Company> companies) {
        String oldEligibility = (String) eligibilityCompany.getSelectedItem();
        String oldReport = (String) reportCompany.getSelectedItem();

        eligibilityCompany.removeAllItems();
        reportCompany.removeAllItems();

        for (Company c : companies) {
            eligibilityCompany.addItem(c.getName());
            reportCompany.addItem(c.getName());
        }

        if (oldEligibility != null) {
            eligibilityCompany.setSelectedItem(oldEligibility);
        }

        if (oldReport != null) {
            reportCompany.setSelectedItem(oldReport);
        }
    }

    private void updateOverview(
        ArrayList<Student> students,
        ArrayList<Company> companies
    ) {
        JPanel overview = (JPanel) content.getComponent(0);
        JPanel wrapper = (JPanel) overview.getComponent(1);
        JPanel cards = (JPanel) wrapper.getComponent(0);

        double highest = students.stream()
            .mapToDouble(Student::getCgpa)
            .max()
            .orElse(0.0);

        updateCard(cards, "Total Students", String.valueOf(students.size()));
        updateCard(cards, "Total Companies", String.valueOf(companies.size()));
        updateCard(cards, "Highest CGPA", String.format("%.2f", highest));
    }

    private void updateCard(JPanel cards, String name, String value) {
        for (Component component : cards.getComponents()) {
            if (component instanceof JPanel card) {
                for (Component child : card.getComponents()) {
                    if (child instanceof JLabel label
                            && name.equals(label.getName())) {
                        label.setText(value);
                    }
                }
            }
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this, message, "Error", JOptionPane.ERROR_MESSAGE
        );
    }
}
