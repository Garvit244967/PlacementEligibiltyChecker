import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in);
             PlacementManager manager = new PlacementManager()) {

            // Insert sample companies only when they are not already in MySQL.
            if (manager.findCompany("Google") == null) {
                manager.addCompany(new Company("Google", 8.0, 0));
            }
            if (manager.findCompany("TCS") == null) {
                manager.addCompany(new Company("TCS", 6.5, 1));
            }

            int choice = 0;
            do {
                System.out.println("\n================================");
                System.out.println(" STUDENT PLACEMENT CHECKER");
                System.out.println("================================");
                System.out.println("1. Add Student");
                System.out.println("2. View All Students");
                System.out.println("3. Add Company");
                System.out.println("4. Check Eligibility");
                System.out.println("5. Display Eligible Students");
                System.out.println("6. Rank Students");
                System.out.println("7. Export Placement Report");
                System.out.println("8. Exit");
                System.out.print("Enter your choice: ");

                if (!sc.hasNextInt()) {
                    System.out.println("Please enter a number from 1 to 8.");
                    sc.nextLine();
                    continue;
                }
                choice = sc.nextInt();
                sc.nextLine();

                try {
                    switch (choice) {
                        case 1 -> {
                            System.out.print("Enter Name: ");
                            String name = sc.nextLine().trim();
                            System.out.print("Enter Roll Number: ");
                            int roll = sc.nextInt();
                            System.out.print("Enter CGPA: ");
                            double cgpa = sc.nextDouble();
                            System.out.print("Enter Backlogs: ");
                            int backlogs = sc.nextInt();
                            sc.nextLine();

                            if (name.isEmpty() || cgpa < 0 || cgpa > 10 || backlogs < 0) {
                                System.out.println("Invalid student details.");
                            } else {
                                manager.addStudent(new Student(name, roll, cgpa, backlogs));
                            }
                        }
                        case 2 -> manager.displayStudents();
                        case 3 -> {
                            System.out.print("Company Name: ");
                            String company = sc.nextLine().trim();
                            System.out.print("Minimum CGPA: ");
                            double minCgpa = sc.nextDouble();
                            System.out.print("Maximum Backlogs: ");
                            int maxBacklogs = sc.nextInt();
                            sc.nextLine();

                            if (company.isEmpty() || minCgpa < 0 || minCgpa > 10 || maxBacklogs < 0) {
                                System.out.println("Invalid company criteria.");
                            } else if (manager.findCompany(company) != null) {
                                System.out.println("Company already exists!");
                            } else {
                                manager.addCompany(new Company(company, minCgpa, maxBacklogs));
                            }
                        }
                        case 4 -> {
                            System.out.print("Enter Roll Number: ");
                            int roll = sc.nextInt();
                            sc.nextLine();
                            System.out.print("Enter Company Name: ");
                            String company = sc.nextLine().trim();

                            Student student = manager.findStudent(roll);
                            Company c = manager.findCompany(company);

                            if (student == null) System.out.println("Student not found!");
                            else if (c == null) System.out.println("Company not found!");
                            else if (manager.isEligible(student, c))
                                System.out.println("Student is ELIGIBLE!");
                            else System.out.println("Student is NOT ELIGIBLE!");
                        }
                        case 5 -> {
                            System.out.print("Enter Company Name: ");
                            manager.displayEligible(sc.nextLine().trim());
                        }
                        case 6 -> manager.rankStudents();
                        case 7 -> {
                            System.out.print("Enter Company Name: ");
                            manager.exportReport(sc.nextLine().trim());
                        }
                        case 8 -> System.out.println("Thank you!");
                        default -> System.out.println("Invalid choice!");
                    }
                } catch (SQLException e) {
                    System.out.println("Database operation failed: " + e.getMessage());
                } catch (java.util.InputMismatchException e) {
                    System.out.println("Invalid input. Please enter the expected type.");
                    sc.nextLine();
                }
            } while (choice != 8);

        } catch (SQLException e) {
            System.out.println("Could not connect to MySQL.");
            System.out.println("Check MySQL is running, database exists, and credentials are correct.");
            System.out.println("Details: " + e.getMessage());
        }
    }
}
