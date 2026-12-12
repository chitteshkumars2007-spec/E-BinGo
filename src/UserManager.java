import java.util.ArrayList;
import java.util.Scanner;

public class UserManager {
    // Users stay in memory while the program is running.
    private final ArrayList<User> users = new ArrayList<>();
    private final Scanner scanner;
    private int nextUserId = 1;

    public UserManager(Scanner scanner) {
        this.scanner = scanner;
    }

    public void registerNewUser() {
        // Repeat each prompt until the entered value is valid.
        String userName;
        do {
            System.out.print("Enter user name: ");
            userName = scanner.nextLine().trim();
            if (userName.isEmpty()) {
                System.out.println("User name cannot be empty.");
            }
        } while (userName.isEmpty());

        String phoneNumber;
        do {
            System.out.print("Enter 10-digit phone number: ");
            phoneNumber = scanner.nextLine().trim();
            if (!phoneNumber.matches("\\d{10}")) {
                System.out.println("Phone number must contain exactly 10 digits.");
            }
        } while (!phoneNumber.matches("\\d{10}"));

        String address;
        do {
            System.out.print("Enter address: ");
            address = scanner.nextLine().trim();
            if (address.isEmpty()) {
                System.out.println("Address cannot be empty.");
            }
        } while (address.isEmpty());

        // Assign the next ID while protecting the shared list from dashboard reads.
        int registeredUserId;
        synchronized (users) {
            registeredUserId = nextUserId;
            users.add(new User(registeredUserId, userName, phoneNumber, address));
            nextUserId++;
        }
        System.out.println("User registered successfully. User ID: " + registeredUserId);
    }

    public void displayAllUsers() {
        ArrayList<User> userSnapshot = getUsers();
        if (userSnapshot.isEmpty()) {
            System.out.println("No users have been registered yet.");
            return;
        }

        System.out.println("\nRegistered Users:");
        for (User user : userSnapshot) {
            System.out.println("------------------------------");
            System.out.println("User ID: " + user.getUserId());
            System.out.println("User Name: " + user.getUserName());
            System.out.println("Phone Number: " + user.getPhoneNumber());
            System.out.println("Address: " + user.getAddress());
        }
    }

    public boolean hasUserId(int userId) {
        synchronized (users) {
            for (User user : users) {
                if (user.getUserId() == userId) {
                    return true;
                }
            }
        }
        return false;
    }

    public ArrayList<User> getUsers() {
        ArrayList<User> userSnapshot = new ArrayList<>();
        synchronized (users) {
            for (User user : users) {
                userSnapshot.add(new User(
                        user.getUserId(),
                        user.getUserName(),
                        user.getPhoneNumber(),
                        user.getAddress()));
            }
        }
        return userSnapshot;
    }
}
