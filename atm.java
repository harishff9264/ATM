
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ================= TRANSACTION ABSTRACT CLASS =================

abstract class Transaction {

    private static int counter = 1001;

    protected String transactionId;
    protected String type;
    protected double amount;
    protected String timestamp;

    public Transaction(String type, double amount) {

        this.transactionId = "TXN" + counter++;
        this.type = type;
        this.amount = amount;

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        this.timestamp = LocalDateTime.now().format(formatter);
    }

    public abstract void display();
}

// ================= DEPOSIT CLASS =================

class Deposit extends Transaction {

    public Deposit(double amount) {
        super("DEPOSIT", amount);
    }

    @Override
    public void display() {

        System.out.println(
                transactionId + " | " +
                type + " | Rs." + amount +
                " | " + timestamp
        );
    }
}

// ================= WITHDRAWAL CLASS =================

class Withdrawal extends Transaction {

    public Withdrawal(double amount) {
        super("WITHDRAWAL", amount);
    }

    @Override
    public void display() {

        System.out.println(
                transactionId + " | " +
                type + " | Rs." + amount +
                " | " + timestamp
        );
    }
}

// ================= BALANCE ENQUIRY CLASS =================

class BalanceEnquiry extends Transaction {

    public BalanceEnquiry(double balance) {
        super("BALANCE ENQUIRY", balance);
    }

    @Override
    public void display() {

        System.out.println(
                transactionId + " | " +
                type + " | Rs." + amount +
                " | " + timestamp
        );
    }
}

// ================= ACCOUNT CLASS =================

class Account {

    private String accountNumber;
    private String pin;
    private double balance;

    public Account(String accountNumber,
                   String pin,
                   double balance) {

        this.accountNumber = accountNumber;
        this.pin = pin;
        this.balance = balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public boolean validatePin(String enteredPin) {
        return pin.equals(enteredPin);
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        balance += amount;
    }

    public void withdraw(double amount) {
        balance -= amount;
    }
}

// ================= ATM OPERATIONS INTERFACE =================

interface ATMOperations {

    void checkBalance();

    void withdraw(double amount);

    void deposit(double amount);

    void miniStatement();
}

// ================= AUTHENTICATION SERVICE =================

class AuthenticationService {

    private int attempts = 0;

    private final int MAX_ATTEMPTS = 3;

    public boolean authenticate(Account account,
                                String enteredPin) {

        if (attempts >= MAX_ATTEMPTS) {

            System.out.println("ATM session is locked!");

            return false;
        }

        if (account.validatePin(enteredPin)) {

            System.out.println("Login successful!");

            return true;
        }

        attempts++;

        System.out.println("Invalid PIN!");

        if (attempts >= MAX_ATTEMPTS) {

            System.out.println("Maximum attempts reached.");
            System.out.println("ATM session locked!");

        } else {

            System.out.println(
                    "Attempts remaining: " +
                    (MAX_ATTEMPTS - attempts)
            );
        }

        return false;
    }

    public boolean isLocked() {
        return attempts >= MAX_ATTEMPTS;
    }
}

// ================= ATM CLASS =================

class ATM implements ATMOperations {

    private Account account;

    private ArrayList<Transaction> transactions =
            new ArrayList<>();

    private final double WITHDRAWAL_LIMIT = 20000;

    public ATM(Account account) {
        this.account = account;
    }

    // BALANCE ENQUIRY

    @Override
    public void checkBalance() {

        double balance = account.getBalance();

        System.out.println(
                "Available Balance: Rs." + balance
        );

        transactions.add(new BalanceEnquiry(balance));
    }

    // CASH WITHDRAWAL

    @Override
    public void withdraw(double amount) {

        try {

            if (amount <= 0) {

                throw new IllegalArgumentException(
                        "Amount must be positive."
                );
            }

            if (amount > WITHDRAWAL_LIMIT) {

                throw new IllegalArgumentException(
                        "Maximum withdrawal limit is Rs.20000."
                );
            }

            if (amount > account.getBalance()) {

                throw new IllegalArgumentException(
                        "Insufficient balance."
                );
            }

            account.withdraw(amount);

            transactions.add(new Withdrawal(amount));

            System.out.println(
                    "Withdrawal successful!"
            );

            System.out.println(
                    "Remaining Balance: Rs." +
                    account.getBalance()
            );

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "Error: " + e.getMessage()
            );
        }
    }

    // CASH DEPOSIT

    @Override
    public void deposit(double amount) {

        try {

            if (amount <= 0) {

                throw new IllegalArgumentException(
                        "Deposit amount must be positive."
                );
            }

            account.deposit(amount);

            transactions.add(new Deposit(amount));

            System.out.println(
                    "Deposit successful!"
            );

            System.out.println(
                    "Updated Balance: Rs." +
                    account.getBalance()
            );

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "Error: " + e.getMessage()
            );
        }
    }

    // MINI STATEMENT

    @Override
    public void miniStatement() {

        System.out.println(
                "\n========== MINI STATEMENT =========="
        );

        if (transactions.isEmpty()) {

            System.out.println(
                    "No transactions available."
            );

            return;
        }

        int start = Math.max(
                0, transactions.size() - 5
        );

        for (int i = start;
             i < transactions.size(); i++) {

            transactions.get(i).display();
        }

        System.out.println(
                "===================================="
        );
    }
}

// ================= MAIN CLASS =================

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // SAMPLE BANK ACCOUNT

        Account account = new Account(
                "1234567890",
                "1234",
                10000
        );

        AuthenticationService auth =
                new AuthenticationService();

        System.out.println(
                "================================"
        );

        System.out.println(
                "       WELCOME TO JAVA ATM"
        );

        System.out.println(
                "================================"
        );

        System.out.println(
                "ATM Simulation System"
        );

        // ACCOUNT NUMBER VALIDATION

        System.out.print(
                "\nEnter Account Number: "
        );

        String accNo = sc.nextLine();

        if (!account.getAccountNumber().equals(accNo)) {

            System.out.println(
                    "Invalid Account Number!"
            );

            sc.close();
            return;
        }

        // PIN AUTHENTICATION

        boolean loggedIn = false;

        while (!loggedIn) {

            System.out.print("Enter PIN: ");

            String pin = sc.nextLine();

            loggedIn = auth.authenticate(
                    account, pin
            );

            if (auth.isLocked()) {

                sc.close();
                return;
            }
        }

        // ATM OBJECT

        ATM atm = new ATM(account);

        int choice = 0;

        // ATM MENU

        while (choice != 5) {

            System.out.println(
                    "\n========== ATM MENU =========="
            );

            System.out.println(
                    "1. Balance Enquiry"
            );

            System.out.println(
                    "2. Cash Withdrawal"
            );

            System.out.println(
                    "3. Cash Deposit"
            );

            System.out.println(
                    "4. Mini Statement"
            );

            System.out.println(
                    "5. Exit"
            );

            System.out.println(
                    "=============================="
            );

            try {

                System.out.print(
                        "Enter your choice: "
                );

                choice = Integer.parseInt(
                        sc.nextLine()
                );

                switch (choice) {

                    case 1:

                        atm.checkBalance();

                        break;

                    case 2:

                        System.out.print(
                                "Enter withdrawal amount: "
                        );

                        double withdrawAmount =
                                Double.parseDouble(
                                        sc.nextLine()
                                );

                        atm.withdraw(withdrawAmount);

                        break;

                    case 3:

                        System.out.print(
                                "Enter deposit amount: "
                        );

                        double depositAmount =
                                Double.parseDouble(
                                        sc.nextLine()
                                );

                        atm.deposit(depositAmount);

                        break;

                    case 4:

                        atm.miniStatement();

                        break;

                    case 5:

                        System.out.println(
                                "Thank you for using Java ATM!"
                        );

                        System.out.println(
                                "Have a nice day!"
                        );

                        break;

                    default:

                        System.out.println(
                                "Invalid choice! Try again."
                        );
                }

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input! Please enter a number."
                );
            }
        }

        sc.close();
    }
}
