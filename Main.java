import java.sql.*;
import java.util.Scanner;

public class Main {
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== Banking System ===");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Check Balance");
            System.out.println("5. Exit");

            System.out.print("Enter choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1 : createAccount();
                case 2 : deposit();
                case 3 : withdraw();
                case 4 : checkBalance();
                case 5 : {
                    System.out.println("Visit Again!");
                    return;
                }
                default : System.out.println("Invalid choice!");
            }
        }
    }

    static void createAccount() {
        System.out.print("Enter name: ");
        String name = scanner.nextLine();

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return;
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO Account (Name) VALUES (?)"
            );
            ps.setString(1, name);
            ps.executeUpdate();
            System.out.println("Account Created!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void deposit() {
        System.out.print("Enter Account No: ");
        int accNo = scanner.nextInt();
        System.out.print("Enter Amount: ");
        double amt = scanner.nextDouble();

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return;
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE Account SET Balanace = Balanace + ? WHERE Account_No = ?"
            );
            ps.setDouble(1, amt);
            ps.setInt(2, accNo);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Deposit Successful!" : "Account Not Found!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void withdraw() {
        System.out.print("Enter Account No: ");
        int accNo = scanner.nextInt();
        System.out.print("Enter Amount: ");
        double amt = scanner.nextDouble();

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return;

            PreparedStatement check = conn.prepareStatement(
                "SELECT Balanace FROM Account WHERE Account_No = ?"
            );
            check.setInt(1, accNo);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                double bal = rs.getDouble("Balanace");
                if (bal >= amt) {
                    PreparedStatement ps = conn.prepareStatement(
                        "UPDATE Account SET Balanace = Balanace - ? WHERE Account_No = ?"
                    );
                    ps.setDouble(1, amt);
                    ps.setInt(2, accNo);
                    ps.executeUpdate();
                    System.out.println("Withdrawal Successful!");
                } else {
                    System.out.println("Insufficient Balance!");
                }
            } else {
                System.out.println(" Account Not Found!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void checkBalance() {
        System.out.print("Enter Account No: ");
        int accNo = scanner.nextInt();

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return;
            PreparedStatement ps = conn.prepareStatement(
                "SELECT Name, Balanace FROM Account WHERE Account_No = ?"
            );
            ps.setInt(1, accNo);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Name: " + rs.getString("Name"));
                System.out.println("Balance: $" + rs.getDouble("Balanace"));
            } else {
                System.out.println("⚠️ Account Not Found!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
