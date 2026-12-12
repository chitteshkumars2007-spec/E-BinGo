import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        UserManager userManager = new UserManager(scanner);
        WasteManager wasteManager = new WasteManager(scanner, userManager);
        DashboardServer dashboardServer = new DashboardServer(userManager, wasteManager);
        boolean running = true;

        // Keep showing the menu until the user chooses Exit.
        while (running) {
            System.out.println();
            System.out.println("==================================");
            System.out.println("E-BinGO – WASTE MANAGEMENT SYSTEM");
            System.out.println("==================================");
            System.out.println("1. Register New User");
            System.out.println("2. View All Users");
            System.out.println("3. Add Waste Materials");
            System.out.println("4. View Waste Records");
            System.out.println("5. Update Waste Records");
            System.out.println("6. Delete Waste Records");
            System.out.println("7. Dashboard");
            System.out.println("8. Exit");
            System.out.print("Enter your choice: ");

            // Handle non-numeric input without stopping the program.
            if (!scanner.hasNextInt()) {
                System.out.println("Invalid choice. Please enter a number from 1 to 8.");
                scanner.nextLine();
                continue;
            }

            int choice = scanner.nextInt();
            scanner.nextLine();

            // Start the web dashboard without stopping the console menu.
            switch (choice) {
                case 1:
                    userManager.registerNewUser();
                    break;
                case 2:
                    userManager.displayAllUsers();
                    break;
                case 3:
                    wasteManager.addWasteMaterials();
                    break;
                case 4:
                    wasteManager.displayWasteRecordsForUser();
                    break;
                case 5:
                    wasteManager.updateWasteRecord();
                    break;
                case 6:
                    wasteManager.deleteWasteRecord();
                    break;
                case 7:
                    dashboardServer.start();
                    break;
                case 8:
                    System.out.println("Thank you for using E-BinGO. Goodbye!");
                    dashboardServer.stop();
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number from 1 to 8.");
            }
        }

        scanner.close();
    }
}
