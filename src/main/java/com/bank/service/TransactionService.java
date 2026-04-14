package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.dao.TransactionDAO;
import com.bank.dao.UserDAO;
import com.bank.entity.Account;
import com.bank.entity.StatementDTO;
import com.bank.entity.Transaction;
import com.bank.entity.Role;
import com.bank.entity.User;
import com.bank.util.ValidationUtils;

import java.sql.Timestamp;
import java.util.List;
import java.util.Random;

public class TransactionService {
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final AccountDAO accountDAO = new AccountDAO();
    private final AccountService accountService = new AccountService();
    private final UserDAO userDAO = new UserDAO();
    private final Random random = new Random();

    public boolean accountExists(String acNo) {
        return accountDAO.findById(acNo) != null;
    }

    private String fetchAccountHolderName(String acNo) {
        Account acc = accountDAO.findById(acNo);
        if (acc == null) return "System";
        User u = userDAO.findById(acc.getUid());
        if (u == null) return "System";
        return (u.getFirstName() + " " + u.getLastName()).trim();
    }

    public void deposit(User sessionAdmin, String acNo, double amount) {
        if (sessionAdmin.getRole() != Role.ADMIN) throw new SecurityException("Only Admins can digitally deposit cash.");
        if (amount <= 0) throw new IllegalArgumentException("Deposit amount must be positive.");
        
        Account account = accountDAO.findById(acNo);
        if (account == null) throw new IllegalArgumentException("Account not found."); // Fail fast already handled by CLI anyway
        if ("BLOCKED".equals(account.getStatus())) throw new IllegalStateException("Account is blocked.");

        double newBalance = account.getBalance() + amount;
        accountDAO.updateBalance(acNo, newBalance);

        String accName = fetchAccountHolderName(acNo);

        Transaction tx = new Transaction(generateTid(), acNo, new Timestamp(System.currentTimeMillis()), amount, "Credit", "System Cash Deposit", acNo, "System", accName);
        transactionDAO.save(tx);
    }

    public void withdraw(User sessionAdmin, String acNo, double amount) {
        if (sessionAdmin.getRole() != Role.ADMIN) throw new SecurityException("Only Admins can digitally burn/withdraw cash.");
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal amount must be positive.");
        
        Account account = accountDAO.findById(acNo);
        if (account == null) throw new IllegalArgumentException("Account not found.");
        if ("BLOCKED".equals(account.getStatus())) throw new IllegalStateException("Account is blocked.");

        if (account.getBalance() < amount) {
            throw new IllegalStateException("Insufficient balance.");
        }

        double newBalance = account.getBalance() - amount;
        accountDAO.updateBalance(acNo, newBalance);
        
        String accName = fetchAccountHolderName(acNo);

        Transaction tx = new Transaction(generateTid(), acNo, new Timestamp(System.currentTimeMillis()), amount, "Debit", acNo, "System Cash Withdrawal", accName, "System");
        transactionDAO.save(tx);
    }

    public void transfer(User sessionUser, String fromAcNo, String toAcNo, double amount, String rawPin) {
        if (amount <= 0) throw new IllegalArgumentException("Transfer amount must be positive.");
        if (fromAcNo.equals(toAcNo)) throw new IllegalArgumentException("Cannot transfer to the same account.");

        Account senderAccount = accountService.getCheckedAccount(sessionUser, fromAcNo);
        if (!senderAccount.getPin().equals(ValidationUtils.hashString(rawPin))) {
            throw new SecurityException("Invalid PIN.");
        }

        if (senderAccount.getBalance() < amount) {
            throw new IllegalStateException("Insufficient balance.");
        }

        Account receiverAccount = accountDAO.findById(toAcNo);
        if (receiverAccount == null) throw new IllegalArgumentException("Receiver account not found.");
        if ("BLOCKED".equals(receiverAccount.getStatus())) throw new IllegalStateException("Receiver account is blocked.");

        String senderFullName = fetchAccountHolderName(fromAcNo);
        String receiverFullName = fetchAccountHolderName(toAcNo);

        // Unified TID
        String transferTid = generateTid();
        Timestamp time = new Timestamp(System.currentTimeMillis());

        // Execute Math
        accountDAO.updateBalance(fromAcNo, senderAccount.getBalance() - amount);
        accountDAO.updateBalance(toAcNo, receiverAccount.getBalance() + amount);

        // Record Sender Transaction (Debit)
        Transaction txSender = new Transaction(transferTid, fromAcNo, time, amount, "Debit", fromAcNo, toAcNo, senderFullName, receiverFullName);
        transactionDAO.save(txSender);

        // Record Receiver Transaction (Credit) - Same perfectly shared TID
        Transaction txReceiver = new Transaction(transferTid, toAcNo, time, amount, "Credit", fromAcNo, toAcNo, senderFullName, receiverFullName);
        transactionDAO.save(txReceiver);
    }

    public void printStatement(User sessionUser, String acNo) {
        accountService.getCheckedAccount(sessionUser, acNo); // Validate ownership
        List<StatementDTO> statements = transactionDAO.getEnrichedStatements(acNo);
        
        System.out.println("--- Statement for Account: " + acNo + " ---");
        for (StatementDTO stmt : statements) {
            System.out.printf("[%s] %s | %s %.2f | From: %s(%s) -> To: %s(%s)\n",
                    stmt.getTimestamp().toString(), stmt.getTid(), stmt.getCrDr(), stmt.getAmount(), 
                    stmt.getSenderName(), stmt.getSenderAcNo(), stmt.getReceiverName(), stmt.getReceiverAcNo());
        }
        System.out.println("------------------------------------------");
    }

    private String generateTid() {
        long generated = (long) (random.nextDouble() * 100_000_000L);
        return String.format("%08d", generated);
    }
}
