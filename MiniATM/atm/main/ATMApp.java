package atm.main;

import atm.exceptions.InsufficientBalanceException;
import atm.exceptions.InvalidAmountException;
import atm.model.Account;
import atm.model.CurrentAccount;
import atm.model.SavingsAccount;
import atm.service.CustomerStore;
import atm.service.PinSecurity;
import atm.service.TransactionTask;
import java.io.IOException;
import java.util.Arrays;
import java.util.Scanner;

/** Console entry point with the same persistent customer accounts as the GUI version. */
public class ATMApp {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            CustomerStore store = new CustomerStore();
            boolean running = true;
            while (running) {
                System.out.println("\n========== MINI ATM ==========");
                System.out.println("1. Existing customer sign-in");
                System.out.println("2. Open a new account");
                System.out.println("3. Exit");
                System.out.print("Choose option: ");
                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1":
                        signIn(scanner, store);
                        break;
                    case "2":
                        createAccount(scanner, store);
                        break;
                    case "3":
                        running = false;
                        break;
                    default:
                        System.out.println("Please choose 1, 2 or 3.");
                }
            }
            System.out.println("Thank you for using Mini ATM.");
        } catch (IOException ex) {
            System.out.println("Could not open the customer database: " + ex.getMessage());
        }
    }

    private static void signIn(Scanner scanner, CustomerStore store) {
        char[] pin = new char[0];
        try {
            System.out.print("Account number: ");
            long accountNo = Long.parseLong(scanner.nextLine().trim());
            System.out.print("PIN: ");
            pin = scanner.nextLine().trim().toCharArray();
            Account account = store.authenticate(accountNo, pin);
            if (account == null) {
                System.out.println("Account number or PIN is incorrect.");
                return;
            }
            System.out.println("\nWelcome back, " + account.getAccountHolderName() + "!");
            accountMenu(scanner, store, account);
        } catch (NumberFormatException ex) {
            System.out.println("Enter a valid account number.");
        } catch (IOException ex) {
            System.out.println("Could not access the customer database: " + ex.getMessage());
        } finally {
            Arrays.fill(pin, '\0');
        }
    }

    private static void createAccount(Scanner scanner, CustomerStore store) {
        char[] pin = new char[0];
        char[] confirm = new char[0];
        try {
            System.out.print("New account number: ");
            long accountNo = Long.parseLong(scanner.nextLine().trim());
            System.out.print("Account holder name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Opening balance (Rs.): ");
            double balance = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Account type (1-Savings, 2-Current): ");
            int type = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Create a 4-6 digit PIN: ");
            pin = scanner.nextLine().trim().toCharArray();
            System.out.print("Confirm PIN: ");
            confirm = scanner.nextLine().trim().toCharArray();

            if (!Arrays.equals(pin, confirm)) {
                System.out.println("PIN entries do not match.");
                return;
            }
            Account account;
            if (type == 2) {
                account = new CurrentAccount(accountNo, name, balance);
            } else if (type == 1) {
                account = new SavingsAccount(accountNo, name, balance);
            } else {
                System.out.println("Choose account type 1 or 2.");
                return;
            }
            store.createCustomer(account, pin);
            System.out.println("Account created and saved. Account number: " + accountNo);
            accountMenu(scanner, store, account);
        } catch (NumberFormatException ex) {
            System.out.println("Account number, balance and account type must be valid numbers.");
        } catch (InvalidAmountException | IllegalArgumentException ex) {
            System.out.println("Could not create account: " + ex.getMessage());
        } catch (IOException ex) {
            System.out.println("Could not save the new account: " + ex.getMessage());
        } finally {
            Arrays.fill(pin, '\0');
            Arrays.fill(confirm, '\0');
        }
    }

    private static void accountMenu(Scanner scanner, CustomerStore store, Account account) {
        boolean signedIn = true;
        while (signedIn) {
            System.out.println("\n===== CUSTOMER MENU =====");
            System.out.println("1. Check balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Mini statement");
            System.out.println("5. Multithreading demo");
            System.out.println("6. Sign out");
            System.out.print("Choose option: ");
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        System.out.printf("Available balance: Rs. %.2f%n", account.getBalance());
                        break;
                    case "2":
                        System.out.print("Amount to deposit: ");
                        account.deposit(Double.parseDouble(scanner.nextLine().trim()));
                        store.saveAccount(account);
                        System.out.printf("Deposit saved. New balance: Rs. %.2f%n", account.getBalance());
                        break;
                    case "3":
                        System.out.print("Amount to withdraw: ");
                        account.withdraw(Double.parseDouble(scanner.nextLine().trim()));
                        store.saveAccount(account);
                        System.out.printf("Withdrawal saved. New balance: Rs. %.2f%n", account.getBalance());
                        break;
                    case "4":
                        System.out.println(account.getMiniStatement(10));
                        break;
                    case "5":
                        concurrencyDemo(account);
                        store.saveAccount(account);
                        System.out.println("Demo result and history saved.");
                        break;
                    case "6":
                        signedIn = false;
                        System.out.println("Signed out.");
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (NumberFormatException ex) {
                System.out.println("Enter a valid number.");
            } catch (InvalidAmountException ex) {
                System.out.println("Invalid amount: " + ex.getMessage());
            } catch (InsufficientBalanceException ex) {
                System.out.println("Transaction declined: " + ex.getMessage());
            } catch (IOException ex) {
                System.out.println("The operation could not be saved: " + ex.getMessage());
            }
        }
    }

    /** Two threads deposit concurrently; synchronized account methods keep the balance safe. */
    private static void concurrencyDemo(Account account) {
        double before = account.getBalance();
        Thread first = new Thread(new TransactionTask(account, 10, true, 10), "Thread-A");
        Thread second = new Thread(new TransactionTask(account, 10, true, 10), "Thread-B");
        first.start();
        second.start();
        try {
            first.join();
            second.join();
            System.out.printf("Expected balance: Rs. %.2f | Actual balance: Rs. %.2f%n",
                    before + 200, account.getBalance());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            System.out.println("Concurrency demo was interrupted.");
        }
    }
}
