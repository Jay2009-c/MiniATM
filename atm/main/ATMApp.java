package atm.main;

import atm.exceptions.InsufficientBalanceException;
import atm.exceptions.InvalidAmountException;
import atm.model.Account;
import atm.model.CurrentAccount;
import atm.model.SavingsAccount;
import atm.service.TransactionTask;
import java.util.Scanner;

/**
 * Entry point of the Mini ATM.
 *
 * Run (from the MiniATM folder):
 *   javac -d out atm/exceptions/*.java atm/model/*.java atm/service/*.java atm/main/*.java
 *   java -cp out atm.main.ATMApp
 * or with command line arguments:
 *   java -cp out atm.main.ATMApp 1001 "Rahul Patil" 5000 1
 *   (account_no, holder_name, balance, type: 1 = Savings, 2 = Current)
 */
public class ATMApp {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Account account = null;

        try {
            // ---- Create the account (command line args OR keyboard input) ----
            if (args.length >= 3) {
                long accNo = Long.parseLong(args[0]);            // wrapper class: String -> long
                String name = args[1];
                double bal = Double.parseDouble(args[2]);        // wrapper class: String -> double
                int type = (args.length >= 4) ? Integer.parseInt(args[3]) : 1;
                account = createAccount(accNo, name, bal, type);
            } else {
                System.out.print("Enter account number      : ");
                long accNo = Long.parseLong(sc.nextLine().trim());
                System.out.print("Enter account holder name : ");
                String name = sc.nextLine().trim();
                System.out.print("Enter opening balance     : ");
                double bal = Double.parseDouble(sc.nextLine().trim());
                System.out.print("Account type (1-Savings, 2-Current): ");
                int type = Integer.parseInt(sc.nextLine().trim());
                account = createAccount(accNo, name, bal, type);
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered. Account not created.");
            return;
        } catch (InvalidAmountException e) {
            System.out.println("Cannot create account: " + e.getMessage());
            return;
        }

        System.out.println("\nWelcome, " + account.getAccountHolderName() + "!");
        System.out.println("Created: " + account);

        // ---- Menu loop ----
        boolean running = true;
        while (running) {
            printMenu();
            if (!sc.hasNextLine()) {
                break;
            }
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        System.out.println("Balance: Rs. " + account.getBalance());
                        break;
                    case "2":
                        System.out.print("Enter amount to deposit: ");
                        double dep = Double.valueOf(sc.nextLine().trim());
                        account.deposit(dep);
                        System.out.println("Deposited. New balance: Rs. " + account.getBalance());
                        break;
                    case "3":
                        System.out.print("Enter amount to withdraw: ");
                        double wd = Double.valueOf(sc.nextLine().trim());
                        account.withdraw(wd);
                        System.out.println("Please collect cash. New balance: Rs. "
                                + account.getBalance());
                        break;
                    case "4":
                        System.out.println(account.getMiniStatement(5));
                        break;
                    case "5":
                        concurrencyDemo(account);
                        break;
                    case "6":
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            } catch (InvalidAmountException e) {
                System.out.println("Invalid amount: " + e.getMessage());
            } catch (InsufficientBalanceException e) {
                System.out.println("Declined: " + e.getMessage()
                        + " (short by Rs. " + e.getShortBy() + ")");
            } finally {
                // finally always runs, whether or not an exception occurred
                if (running) {
                    System.out.println("[Transaction processed]");
                }
            }
        }

        System.out.println("Thank you for using Mini ATM. Total accounts created: "
                + Account.getTotalAccounts());
        sc.close();
    }

    // Polymorphism: returns Account, but the object is Savings or Current
    private static Account createAccount(long accNo, String name, double bal, int type)
            throws InvalidAmountException {
        if (bal < 0) {
            throw new InvalidAmountException("Opening balance cannot be negative.");
        }
        if (type == 2) {
            return new CurrentAccount(accNo, name, bal);
        }
        return new SavingsAccount(accNo, name, bal);
    }

    private static void printMenu() {
        System.out.println("\n===== MINI ATM =====");
        System.out.println("1. Check Balance");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. Mini Statement");
        System.out.println("5. Multithreading demo");
        System.out.println("6. Exit");
        System.out.print("Choose option: ");
    }

    /** Two threads deposit into the same account; synchronized keeps the total correct. */
    private static void concurrencyDemo(Account account) {
        double before = account.getBalance();
        Thread t1 = new Thread(new TransactionTask(account, 10, true, 1000), "Thread-A");
        Thread t2 = new Thread(new TransactionTask(account, 10, true, 1000), "Thread-B");
        t1.start();
        t2.start();
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            System.out.println("Interrupted: " + e.getMessage());
        }
        System.out.println("Expected balance: Rs. " + (before + 20000)
                + " | Actual balance: Rs. " + account.getBalance());
    }
}
