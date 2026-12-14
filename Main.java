
import javax.swing.*;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("\n===== PLACEMENT ELIGIBILITY SYSTEM =====");
        System.out.println("1. Console Menu");
        System.out.println("2. Swing Dashboard");
        System.out.print("Choose mode: ");

        int choice = sc.nextInt();

        if (choice == 1) {

            try (PlacementManager manager = new PlacementManager()) {
                ConsoleMenu.run(manager);

            } catch (SQLException e) {
                System.out.println("Database Error: " + e.getMessage());
            }

        } else if (choice == 2) {

            SwingUtilities.invokeLater(() -> {
                try {
                    PlacementManager manager = new PlacementManager();

                    Dashboard dashboard = new Dashboard(manager);

                    dashboard.setDefaultCloseOperation(
                        JFrame.DISPOSE_ON_CLOSE
                    );

                    dashboard.addWindowListener(
                        new java.awt.event.WindowAdapter() {
                            @Override
                            public void windowClosed(
                                java.awt.event.WindowEvent e
                            ) {
                                try {
                                    manager.close();
                                    System.out.println(
                                        "Database connection closed."
                                    );
                                } catch (SQLException ex) {
                                    ex.printStackTrace();
                                }
                            }
                        }
                    );

                    dashboard.setVisible(true);

                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(
                        null,
                        "Database connection failed: "
                            + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            });

        } else {
            System.out.println("Invalid choice!");
        }
    }
}
