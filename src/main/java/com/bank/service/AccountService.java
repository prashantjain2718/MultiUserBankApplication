package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.entity.Account;
import com.bank.entity.User;

import java.util.List;
import java.util.Random;

public class AccountService {
    private final AccountDAO accountDAO = new AccountDAO();
    private final Random random = new Random();

    public Account createAccount(User sessionUser, String type, String rawPin, double initialDeposit) {
        // Generate unique 12-digit AC_No
        String acNo;
        do {
            long generated = (long) (random.nextDouble() * 1_000_000_000_000L);
            acNo = String.format("%012d", generated);
        } while (accountDAO.findById(acNo) != null);

        Account newAccount = new Account(acNo, sessionUser.getUid(), type, initialDeposit, rawPin, "ACTIVE");
        newAccount.setUname(sessionUser.getUname());

        if (accountDAO.save(newAccount)) {
            return newAccount;
        } else {
            throw new RuntimeException("Failed to create account.");
        }
    }

    public double checkBalance(User sessionUser, String acNo) {
        Account account = getCheckedAccount(sessionUser, acNo);
        return account.getBalance();
    }

    public void closeAccount(User sessionUser, String acNo) {
        Account account = getCheckedAccount(sessionUser, acNo);
        if (account.getBalance() != 0.0) {
            throw new IllegalStateException("Account balance must be exactly 0.00 before closing.");
        }
        if (!accountDAO.deleteById(acNo)) {
            throw new RuntimeException("Failed to close account.");
        }
    }

    protected Account getCheckedAccount(User sessionUser, String acNo) {
        Account account = accountDAO.findById(acNo);
        if (account == null) {
            throw new IllegalArgumentException("Account not found.");
        }
        if (!account.getUid().equals(sessionUser.getUid())) {
            throw new SecurityException("Unauthorized access to account.");
        }
        if ("BLOCKED".equals(account.getStatus())) {
            throw new IllegalStateException("Account is blocked.");
        }
        return account;
    }

    public List<Account> getAccounts(User sessionUser) {
        return accountDAO.findByUid(sessionUser.getUid());
    }
}
