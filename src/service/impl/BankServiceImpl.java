package service.impl;

import domain.Account;
import domain.Customer;
import domain.Transaction;
import domain.Type;
import exceptions.AccountNotFoundException;
import exceptions.InsufficientFundsException;
import exceptions.ValidationException;
import repository.AccountRepository;
import repository.CustomerRepository;
import repository.TransactionRepository;
import service.BankService;
import util.Validation;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class BankServiceImpl implements BankService {
    private final AccountRepository accountRepository = new AccountRepository();
    private final TransactionRepository transactionRepository = new TransactionRepository();
    private final CustomerRepository customerRepository = new CustomerRepository();

    private final Validation<String> validateName = name -> {
      if (name == null || name.isBlank()) throw new ValidationException("Name is required");
    };
    private final Validation<String> validateEmail  = email -> {
      if (email == null || !email.contains("@")) throw new ValidationException("Invalid email");
    };
    private final Validation<String> validateType  = type -> {
        if (type == null || !type.equalsIgnoreCase("SAVINGS") || !type.equalsIgnoreCase("CURRENT")) throw new ValidationException("Type must be SAVINGS or CURRENT");
    };
    private final Validation<Double> validateAmount = amount -> {
        if (amount == null || amount < 0) throw new ValidationException("Amount should be positive");
    };

    @Override
    public String openAccount(String name, String email, String accountType) {
        validateName.validate(name);
        validateEmail.validate(email);
        validateType.validate(accountType);
        String customerId = UUID.randomUUID().toString();
        Customer c = new Customer(customerId, name, email);
        customerRepository.save(c);
        String accountNumber = getAccountNumber();
        Account account = new Account(accountNumber, customerId, (double) 0, accountType);
        accountRepository.save(account);
        return accountNumber;
    }

    @Override
    public List<Account> listAccounts() {
        return accountRepository.findAll().stream()
                .sorted(Comparator.comparing(Account::getAccountNumber))
                .collect(Collectors.toList());
    }

    @Override
    public void deposit(String accountNumber, Double amount, String note) {
        validateAmount.validate(amount);
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found " + accountNumber));
        account.setBalance(account.getBalance() + amount);
        Transaction transaction = new Transaction(UUID.randomUUID().toString(), Type.DEPOSIT, accountNumber, amount, LocalDateTime.now(), note);
        transactionRepository.add(transaction);
    }

    @Override
    public void withdraw(String accountNumber, Double amount, String note) {
        validateAmount.validate(amount);
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found " + accountNumber));
        if (account.getBalance().compareTo(amount) < 0)
            throw new InsufficientFundsException("Insufficient funds");
        account.setBalance(account.getBalance() - amount);
        Transaction transaction = new Transaction(UUID.randomUUID().toString(), Type.WITHDRAW, accountNumber, amount, LocalDateTime.now(), note);
        transactionRepository.add(transaction);
    }

    @Override
    public void transfer(String senderAccountNumber, String receiverAccountNumber, Double amount, String note) {
        validateAmount.validate(amount);
        if (senderAccountNumber.equals(receiverAccountNumber))
            throw new ValidationException("Cannot transfer to your own account");
        Account fromAccount = accountRepository.findByAccountNumber(senderAccountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found " + senderAccountNumber));
        Account toAccount = accountRepository.findByAccountNumber(receiverAccountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found " + receiverAccountNumber));
        if (fromAccount.getBalance().compareTo(amount) < 0)
            throw new InsufficientFundsException("Insufficient funds");
        fromAccount.setBalance(fromAccount.getBalance() - amount);
        toAccount.setBalance(toAccount.getBalance() + amount);
        transactionRepository.add(new Transaction(UUID.randomUUID().toString(), Type.TRANSFER_OUT, senderAccountNumber, amount, LocalDateTime.now(), note));
        transactionRepository.add(new Transaction(UUID.randomUUID().toString(), Type.TRANSFER_IN, receiverAccountNumber, amount, LocalDateTime.now(), note));
    }

    @Override
    public List<Transaction> getStatement(String accountNumber) {
        return transactionRepository.findByAccount(accountNumber).stream()
                .sorted(Comparator.comparing(Transaction::getTimestamp))
                .collect(Collectors.toList());
    }

    @Override
    public List<Account> searchAccountsByCustomerName(String q) {
        String query = q == null ? "" : q.toLowerCase();
        List<Account> result = new ArrayList<>();
        for (Customer c : customerRepository.findAll()) {
            if (c.getName().toLowerCase().contains(query))
                result.addAll(accountRepository.findByCustomerId(c.getId()));
        }
        result.sort(Comparator.comparing(Account::getAccountNumber));
        return result;
    }

    private String getAccountNumber() {
        int size = accountRepository.findAll().size() + 1;
        return String.format("AC%06d", size);
    }
}
