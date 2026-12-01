import java.util.Scanner;

/*
 * Banking System Simulation 
 */
public class BankingSystem {

    // ---------- Constants (values that never change) ----------
    static final int MAX_ACCOUNTS = 20;       // the bank can hold 20 accounts
    static final int MAX_ATTEMPTS = 3;        // login tries allowed
    static final double SAVINGS_MIN = 500.0;  // minimum first deposit for Savings
    static final double CHECKING_MIN = 100.0; // minimum first deposit for Checking

    // ---------- Arrays that store the account information ----------
    static String[] accountNumbers = new String[MAX_ACCOUNTS];
    static String[] names = new String[MAX_ACCOUNTS];
    static String[] types = new String[MAX_ACCOUNTS];
    static String[] pins = new String[MAX_ACCOUNTS];
    static double[] balances = new double[MAX_ACCOUNTS];

    static int accountCount = 0;          // how many accounts exist right now
    static int nextAccountNumber = 1001;  // the number given to the next new account

    static Scanner scanner = new Scanner(System.in);

    // =============================================================
    //                            MAIN
    // =============================================================
    public static void main(String[] args) {
        int choice = 0;

        // The start menu keeps repeating until the user chooses 3 (Exit)
        do {
            System.out.println();
            System.out.println("""
                d8888b.  .d8b.  d8b   db db   dD d8888b. db    db d8888b. d888888b .d8888. db    db
                88  `8D d8' `8b 888o  88 88 ,8P' 88  `8D 88    88 88  `8D `~~88~~' 88'  YP `8b  d8'
                88oooY' 88ooo88 88V8o 88 88,8P   88oobY' 88    88 88oodD'    88    `8bo.    `8bd8'
                88~~~b. 88~~~88 88 V8o88 88`8b   88`8b   88    88 88~~~      88      `Y8b.    88
                88   8D 88   88 88  V888 88 `88. 88 `88. 88b  d88 88         88    db   8D    88
                Y8888P' YP   YP VP   V8P YP   YD 88   YD ~Y8888P' 88         YP    `8888Y'    YP
            """);
            System.out.println("Welcome to Bankruptsy Online Banking System. ");
            System.out.println();
            System.out.println("1. Login");
            System.out.println("2. Create Account");
            System.out.println("3. Exit");
            System.out.println();
            System.out.println("------------------------------");
            System.out.print("Please select a transaction: ");

            if (!scanner.hasNextInt()) {          // the user did not type a whole number
                System.out.println("Invalid input. Please enter a whole number.");
                scanner.nextLine();               // throw away the wrong input
                choice = 0;
            } else {
                choice = scanner.nextInt();
                scanner.nextLine();               // remove the leftover Enter key

                switch (choice) {
                    case 1:
                        int index = login();      // gives the account position, or -1 if login failed
                        if (index != -1) {
                            accountMenu(index);   // menu for the logged-in account
                        }
                        break;
                    case 2:
                        createAccount();
                        break;
                    case 3:
                        System.out.println("Thank you for using the Bankruptsy Online Banking System. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option. Please choose 1-3.");
                }
            }
        } while (choice != 3);
    }

    // =============================================================
    //                        CREATE ACCOUNT
    // =============================================================
    static void createAccount() {
        // ----- Step 1: choose the account type (repeat until 1, 2 or 3) -----
        int choice = 0;
        while (choice < 1 || choice > 3) {
            System.out.println();
            System.out.println("==============================");
            System.out.println("       CREATE ACCOUNT");
            System.out.println("==============================");
            System.out.println();
            System.out.println("1. Savings Account  (minimum deposit: $ " + SAVINGS_MIN + ")");
            System.out.println("2. Checking Account (minimum deposit: $ " + CHECKING_MIN + ")");
            System.out.println("3. Back to Start Menu");
            System.out.println();
            System.out.println("------------------------------");
            System.out.print("Please select a transaction: ");

            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input. Please enter a whole number.");
                scanner.nextLine();
                choice = 0;
            } else {
                choice = scanner.nextInt();
                scanner.nextLine();

                if (choice < 1 || choice > 3) {
                    System.out.println("Invalid option. Please choose 1-3.");
                }
            }
        }

        if (choice == 3) {
            System.out.println("Returning to start menu...");
            return;
        }

        // Stop if the arrays are already full
        if (accountCount >= MAX_ACCOUNTS) {
            System.out.println("Sorry, the bank cannot accept more accounts.");
            return;
        }

        String type;
        double minimum;
        if (choice == 1) {
            type = "Savings";
            minimum = SAVINGS_MIN;
        } else {
            type = "Checking";
            minimum = CHECKING_MIN;
        }

        System.out.println();
        System.out.println("--- New " + type + " Account ---");

        // ----- Step 2: name (cannot be empty) -----
        String name = "";
        while (name.isEmpty()) {
            System.out.print("Enter account holder's name: ");
            name = scanner.nextLine().trim();      // trim() removes extra spaces

            if (name.isEmpty()) {
                System.out.println("Name cannot be empty.");
            }
        }

        // ----- Step 3: initial balance (must be a number and reach the minimum) -----
        double initial = 0;
        boolean validBalance = false;
        while (!validBalance) {
            System.out.print("Enter initial balance: ");

            if (!scanner.hasNextDouble()) {         // the user did not type a number
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine();                 // throw away the wrong input
            } else {
                initial = scanner.nextDouble();
                scanner.nextLine();                 // remove the leftover Enter key

                if (initial < minimum) {
                    System.out.println("A " + type + " account needs at least " + minimum + " to open.");
                } else {
                    validBalance = true;
                }
            }
        }

        // ----- Step 4: PIN (exactly 4 digits, typed twice) -----
        String pin = "";
        boolean validPin = false;
        while (!validPin) {
            System.out.print("Set a 4-digit PIN: ");
            pin = scanner.nextLine().trim();

            // check that every character is a digit
            boolean allDigits = true;
            for (int i = 0; i < pin.length(); i++) {
                char ch = pin.charAt(i);            // the character at position i
                if (ch < '0' || ch > '9') {
                    allDigits = false;
                }
            }

            if (pin.length() != 4 || !allDigits) {
                System.out.println("PIN must be exactly 4 digits.");
            } else {
                System.out.print("Confirm PIN: ");
                String confirm = scanner.nextLine().trim();

                if (pin.equals(confirm)) {
                    validPin = true;
                } else {
                    System.out.println("PINs do not match. Try again.");
                }
            }
        }

        // ----- Step 5: save everything in the next free position -----
        accountNumbers[accountCount] = "" + nextAccountNumber;   // number turned into text
        names[accountCount] = name;
        types[accountCount] = type;
        pins[accountCount] = pin;
        balances[accountCount] = initial;

        System.out.println("Account created successfully!");
        System.out.println("Your account number is: " + nextAccountNumber + " (remember it to log in)");

        accountCount = accountCount + 1;             // one more account now exists
        nextAccountNumber = nextAccountNumber + 1;   // next account gets the next number
    }

    // =============================================================
    //                             LOGIN
    // =============================================================
    // Asks for the account number and PIN. The user has 3 tries.
    // Returns the account's position in the arrays, or -1 if login failed.
    static int login() {
        System.out.println();
        System.out.println("--- Login ---");

        // Nobody can log in if there are no accounts yet
        if (accountCount == 0) {
            System.out.println("No accounts yet. Please create an account first.");
            return -1;
        }

        int attempts = 0;
        int loggedIn = -1;   // stays -1 until the login is correct

        // Keep asking while the user still has tries left and is not logged in yet
        while (attempts < MAX_ATTEMPTS && loggedIn == -1) {
            System.out.print("Enter account number: ");
            String number = scanner.nextLine().trim();
            System.out.print("Enter PIN: ");
            String pin = scanner.nextLine().trim();

            // Search the accounts for this account number
            int index = -1;
            for (int i = 0; i < accountCount; i++) {
                if (accountNumbers[i].equals(number)) {
                    index = i;
                }
            }

            // The account must exist AND the PIN must match
            if (index != -1 && pins[index].equals(pin)) {
                loggedIn = index;
                System.out.println("Login successful!");
            } else {
                attempts = attempts + 1;
                System.out.println("Invalid account number or PIN. Attempts left: "
                        + (MAX_ATTEMPTS - attempts));
            }
        }

        if (loggedIn == -1) {
            System.out.println("Too many failed attempts. Returning to start menu.");
        }
        return loggedIn;
    }

    // =============================================================
    //                   MENU AFTER LOGIN
    // =============================================================
    // Repeats until the user chooses 4 (Logout).
    // "index" tells us which account is logged in.
    static void accountMenu(int index) {
        int choice = 0;

        do {
            System.out.println();
            System.out.println("==============================");
            System.out.println("Welcome, " + names[index]);
            System.out.println("Account Number: " + accountNumbers[index]);
            System.out.println("==============================");
            System.out.println();
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Check Balance");
            System.out.println("4. Logout");
            System.out.println();
            System.out.println("------------------------------");
            System.out.print("Enter your choice: ");

            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input. Please enter a whole number.");
                scanner.nextLine();
                choice = 0;
            } else {
                choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 1:
                        deposit(index);
                        break;
                    case 2:
                        withdraw(index);
                        break;
                    case 3:
                        checkBalance(index);
                        break;
                    case 4:
                        System.out.println("Logging out...");
                        break;
                    default:
                        System.out.println("Invalid option. Please choose 1-4.");
                }
            }
        } while (choice != 4);
    }

    // =============================================================
    //                            DEPOSIT
    // =============================================================
    static void deposit(int index) {
        System.out.println();
        System.out.println("--- Deposit ---");

        // Ask until the user types a number greater than zero
        double amount = 0;
        boolean valid = false;
        while (!valid) {
            System.out.print("Enter amount to deposit: ");

            if (!scanner.hasNextDouble()) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine();
            } else {
                amount = scanner.nextDouble();
                scanner.nextLine();

                if (amount <= 0) {
                    System.out.println("Amount must be greater than zero.");
                } else {
                    valid = true;
                }
            }
        }

        balances[index] = balances[index] + amount;
        System.out.printf("Deposit successful. New balance: $%.2f%n", balances[index]);
    }

    // =============================================================
    //                           WITHDRAW
    // =============================================================
    static void withdraw(int index) {
        System.out.println();
        System.out.println("--- Withdraw ---");

        // Ask until the user types a number greater than zero
        double amount = 0;
        boolean valid = false;
        while (!valid) {
            System.out.print("Enter amount to withdraw: ");

            if (!scanner.hasNextDouble()) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine();
            } else {
                amount = scanner.nextDouble();
                scanner.nextLine();

                if (amount <= 0) {
                    System.out.println("Amount must be greater than zero.");
                } else {
                    valid = true;
                }
            }
        }

        // Balance check: we cannot withdraw more than the balance
        if (amount > balances[index]) {
            System.out.printf("Insufficient funds. Your balance is $%.2f%n", balances[index]);
        } else {
            balances[index] = balances[index] - amount;
            System.out.printf("Withdrawal successful. New balance: $%.2f%n", balances[index]);
        }
    }

    // =============================================================
    //                         CHECK BALANCE
    // =============================================================
    static void checkBalance(int index) {
        System.out.println();
        System.out.println("--- Check Balance ---");
        System.out.println("Account Number: " + accountNumbers[index]);
        System.out.println("Name: " + names[index]);
        System.out.println("Account Type: " + types[index]);
        System.out.printf("Current Balance: $%.2f%n", balances[index]);
    }
}