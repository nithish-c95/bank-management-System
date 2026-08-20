import java.util.*;
import java.time.*;

class Transaction {
    LocalDateTime timestamp;
    String type, description;
    double amount;

    Transaction(LocalDateTime t, String type, double amount, String desc) {
        timestamp = t; this.type = type; this.amount = amount; description = desc;
    }

    LocalDateTime getTimestamp() { return timestamp; }
    String getType() { return type; }
    double getAmount() { return amount; }
    String getDescription() { return description; }
}

class Account {
    Integer id;
    String customerName;
    double balance;
    NavigableMap<LocalDateTime, Transaction> transactions = new TreeMap<>();

    Account(Integer id, String name, double balance) {
        this.id = id; customerName = name; this.balance = balance;
    }

    Integer getId() { return id; }
    String getCustomerName() { return customerName; }
    double getBalance() { return balance; }
    NavigableMap<LocalDateTime, Transaction> getTransactions() { return transactions; }
}

class BankLedger {
    TreeMap<Integer, Account> accounts = new TreeMap<>();

    static String fmt(double v) { return String.format("₹%,.2f", v); }
    static String fmtSigned(double v) { return (v >= 0 ? "+" : "-") + fmt(Math.abs(v)); }

    void addAccount(int id, String name, double balance) {
        accounts.put(id, new Account(id, name, balance));
        System.out.printf("[SUCCESS] Account %d created for %s | Balance: %s%n", id, name, fmt(balance));
    }

    void addMoney(int id, double amount, LocalDateTime time, String desc) {
        Account a = accounts.get(id);
        a.balance += amount;
        a.transactions.put(time, new Transaction(time, "CREDIT", amount, desc));
        System.out.printf("[SUCCESS] Account %d credited with %s | New Balance: %s%n", id, fmtSigned(amount), fmt(a.balance));
    }

    void debitMoney(int id, double amount, LocalDateTime time, String desc) {
        Account a = accounts.get(id);
        if (a.balance < amount) { System.out.println("[ERROR] Insufficient funds"); return; }
        a.balance -= amount;
        a.transactions.put(time, new Transaction(time, "DEBIT", -amount, desc));
        System.out.printf("[SUCCESS] Account %d debited with %s | New Balance: %s%n", id, fmtSigned(-amount), fmt(a.balance));
    }

    void getStatement(int id, LocalDateTime start, LocalDateTime end) {
        Account a = accounts.get(id);
        NavigableMap<LocalDateTime, Transaction> range = a.transactions.subMap(start, true, end, true);

        System.out.println("=".repeat(60));
        System.out.printf("         ACCOUNT STATEMENT: %d (%s)%n", id, a.customerName);
        System.out.printf("         Filter Period: %s to %s%n", start.toLocalDate(), end.toLocalDate());
        System.out.println("=".repeat(60));
        System.out.printf("%-21s| %-8s| %-11s| %s%n", "DATE & TIME", "TYPE", "AMOUNT", "DESCRIPTION");
        System.out.println("-".repeat(60));
        for (Transaction t : range.values())
            System.out.printf("%-21s| %-8s| %-11s| %s%n", t.timestamp, t.type, fmtSigned(t.amount), t.description);
        System.out.println("-".repeat(60));
        System.out.printf("Statement complete (%d transaction(s) found in date range)%n", range.size());
    }
}

class Main {
    static void banner() {
        System.out.println("=".repeat(60));
        System.out.println("              SECUREBANK — CONSOLE MENU");
        System.out.println("=".repeat(60));
        System.out.println("1. Add Account");
        System.out.println("2. Add Money (Deposit)");
        System.out.println("3. Debit Money (Withdrawal)");
        System.out.println("4. Display User Statement");
        System.out.println("5. Exit");
        System.out.println("=".repeat(60));
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        BankLedger bank = new BankLedger();

        while (true) {
            banner();
            System.out.print("Select Option: ");
            int choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1 -> {
                    System.out.print("Enter Account ID: ");
                    int id = Integer.parseInt(sc.nextLine());
                    System.out.print("Enter Customer Name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Initial Balance: ");
                    double bal = Double.parseDouble(sc.nextLine());
                    bank.addAccount(id, name, bal);
                }
                case 2, 3 -> {
                    System.out.print("Enter Account ID: ");
                    int id = Integer.parseInt(sc.nextLine());
                    System.out.print("Enter Amount: ");
                    double amt = Double.parseDouble(sc.nextLine());
                    System.out.print("Enter Date-Time (YYYY-MM-DDTHH:MM:SS): ");
                    LocalDateTime time = LocalDateTime.parse(sc.nextLine());
                    System.out.print("Enter Description: ");
                    String desc = sc.nextLine();
                    if (choice == 2) bank.addMoney(id, amt, time, desc);
                    else bank.debitMoney(id, amt, time, desc);
                }
                case 4 -> {
                    System.out.print("Enter Account ID: ");
                    int id = Integer.parseInt(sc.nextLine());
                    System.out.print("Enter Start Date-Time: ");
                    LocalDateTime start = LocalDateTime.parse(sc.nextLine());
                    System.out.print("Enter End Date-Time: ");
                    LocalDateTime end = LocalDateTime.parse(sc.nextLine());
                    bank.getStatement(id, start, end);
                }
                case 5 -> {
                    System.out.println("Exiting SecureBank. Goodbye!");
                    return;
                }
            }
        }
    }
}