package app;

import service.BankService;
import service.impl.BankServiceImpl;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BankService bankService = new BankServiceImpl();
        boolean running = true;
        while (running) {
            System.out.println("Welcome to Console Bank");
            System.out.println("""
                    1. Open Account
                    2. Deposit
                    3. Withdraw
                    4. Transfer
                    5. Account Statement
                    6. List Accounts
                    7. Search Accounts by Customer Name
                    0. Exit
                    """);
            System.out.println("CHOOSE: ");
            String choice = scanner.nextLine().trim();
            System.out.println("CHOICE: " + choice);

            switch (choice) {
                case "1" -> openAccount(scanner, bankService);
                case "2" -> deposit(scanner, bankService);
                case "3" -> withdraw(scanner, bankService);
                case "4" -> transfer(scanner, bankService);
                case "5" -> statement(scanner, bankService);
                case "6" -> listAccount(scanner, bankService);
                case "7" -> searchAccount(scanner, bankService);
                case "0" -> running = false;
            }
        }
    }

    private static void openAccount(Scanner scanner, BankService bankService) {
        System.out.println("Enter Customer Name: ");
        String name = scanner.nextLine().trim();
        System.out.println("Enter Customer Email: ");
        String email = scanner.nextLine().trim();
        System.out.println("Account Type (SAVINGS/CURRENT): ");
        String type = scanner.nextLine().trim();
        System.out.println("Enter Initial Deposit(optional, blank for 0): ");
        String initialDeposit = scanner.nextLine().trim();
        if (initialDeposit.isEmpty()) initialDeposit = "0";
        Double initial = Double.valueOf(initialDeposit);
        String accountNumber = bankService.openAccount(name, email, type);
        if(initial > 0)
            bankService.deposit(accountNumber, initial, "Initial Deposit");
        System.out.println("Account opened successfully | " + accountNumber);
    }

    private static void deposit(Scanner scanner, BankService bankService) {
        System.out.println("Enter Account Number: ");
        String accountNumber = scanner.nextLine().trim();
        System.out.println("Enter amount to deposit: ");
        Double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.deposit(accountNumber, amount, "Deposit");
        System.out.println("Account deposited successfully | " + accountNumber);
    }

    private static void withdraw(Scanner scanner,  BankService bankService) {
        System.out.println("Enter Account Number: ");
        String accountNumber = scanner.nextLine().trim();
        System.out.println("Enter amount to withdraw: ");
        Double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.withdraw(accountNumber, amount, "Withdraw");
        System.out.println("Account withdraw successfully | " + accountNumber);
    }

    private static void transfer(Scanner scanner,  BankService bankService) {
        System.out.println("Enter your account number: ");
        String senderAccountNumber = scanner.nextLine().trim();
        System.out.println("Enter receiver account number: ");
        String receiverAccountNumber = scanner.nextLine().trim();
        System.out.println("Enter amount to transfer: ");
        Double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.transfer(senderAccountNumber, receiverAccountNumber, amount, "Transfer");
        System.out.println("Amount transferred successfully from " + senderAccountNumber + " to " + receiverAccountNumber + " of " + amount);
    }

    private static void statement(Scanner scanner, BankService bankService) {
        System.out.println("Enter your account number: ");
        String accountNumber = scanner.nextLine().trim();
        bankService.getStatement(accountNumber).forEach(t -> {
            System.out.println(t.getTimestamp() + " | " + t.getType() + " | " + t.getAmount() + " | " + t.getNote());
        });
    }

    private static void listAccount(Scanner scanner, BankService bankService) {
        bankService.listAccounts().forEach(a -> {
            System.out.println(a.getAccountNumber() + " | " + a.getAccountType() + " | " + a.getBalance());
        });
    }

    private static void searchAccount(Scanner scanner,  BankService bankService) {
        System.out.println("Customer Name contains: ");
        String q = scanner.nextLine().trim();
        bankService.searchAccountsByCustomerName(q).forEach(
                account -> System.out.println(account.getAccountNumber() + " | " + account.getAccountType() + " | " + account.getBalance())
        );
    }
}