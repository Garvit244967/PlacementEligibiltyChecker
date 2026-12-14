
import java.sql.SQLException;
import java.util.Scanner;

public class ConsoleMenu {

    public static void run(PlacementManager manager) {

        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n================================");
            System.out.println(" PLACEMENT ELIGIBILITY SYSTEM");
            System.out.println("================================");
            System.out.println("1. Add Student");
            System.out.println("2. Display Students");
            System.out.println("3. Add Company");
            System.out.println("4. Display Companies");
            System.out.println("5. Check Eligible Students");
            System.out.println("6. Student Rankings");
            System.out.println("7. Export Placement Report");
            System.out.println("8. Exit");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            try {
                switch (choice) {

                    case 1:
                        System.out.print("Enter student name: ");
                        String name = sc.nextLine();

                        System.out.print("Enter roll number: ");
                        int roll = sc.nextInt();

                        System.out.print("Enter CGPA: ");
                        double cgpa = sc.nextDouble();

                        System.out.print("Enter backlogs: ");
                        int backlogs = sc.nextInt();

                        manager.addStudent(
                            new Student(name, roll, cgpa, backlogs)
                        );
                        break;

                    case 2:
                        manager.displayStudents();
                        break;

                    case 3:
                        System.out.print("Company name: ");
                        String company = sc.nextLine();

                        System.out.print("Minimum CGPA: ");
                        double minCgpa = sc.nextDouble();

                        System.out.print("Maximum backlogs: ");
                        int maxBacklogs = sc.nextInt();

                        manager.addCompany(
                            new Company(company, minCgpa, maxBacklogs)
                        );
                        break;

                    case 4:
                        manager.displayCompanies();
                        break;

                    case 5:
                        System.out.print("Enter company name: ");
                        String companyName = sc.nextLine();

                        manager.displayEligible(companyName);
                        break;

                    case 6:
                        manager.rankStudents();
                        break;

                    case 7:
                        System.out.print("Enter company name: ");
                        String reportCompany = sc.nextLine();

                        manager.exportReport(reportCompany);
                        break;

                    case 8:
                        System.out.println("Exiting Console Menu...");
                        break;

                    default:
                        System.out.println("Invalid choice!");
                }

            } catch (SQLException e) {
                System.out.println("Database Error: " + e.getMessage());
            }

        } while (choice != 8);
    }
}
