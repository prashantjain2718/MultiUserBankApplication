package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.dao.AdminDAO;
import com.bank.dao.UserDAO;
import com.bank.entity.Account;
import com.bank.entity.Role;
import com.bank.entity.User;

import java.util.List;

public class AdminService {
    private final UserDAO userDAO = new UserDAO();
    private final AccountDAO accountDAO = new AccountDAO();
    private final AdminDAO adminDAO = new AdminDAO();

    private void checkAdminAccess(User sessionUser) {
        if (sessionUser == null || sessionUser.getRole() != Role.ADMIN) {
            throw new SecurityException("UnauthorizedException: Admin credentials required.");
        }
    }

    public void listPendingDeletions(User adminSession) {
        checkAdminAccess(adminSession);
        List<User> pending = adminDAO.getPendingDeletions();
        if (pending.isEmpty()) {
            System.out.println("No pending deletion requests.");
            return;
        }
        System.out.println("--- Pending Deletion Requests ---");
        for (User u : pending) {
            System.out.println("UID: " + u.getUid() + " | Username: " + u.getUname() + " | Name: " + u.getFirstName() + " " + u.getLastName() + " | Req_At: " + u.getDeletionRequestedAt());
        }
    }

    public void processDeletionRequest(User adminSession, String targetUid, boolean isApproved) {
        checkAdminAccess(adminSession);
        
        User target = userDAO.findById(targetUid);
        if (target == null) throw new IllegalArgumentException("User not found.");
        if (target.getDeletionRequestedAt() == null) throw new IllegalStateException("User hasn't requested deletion.");

        if (!isApproved) {
            adminDAO.rejectDeletion(targetUid);
            System.out.println("User deletion rejected. Status reverted to ACTIVE.");
            return;
        }

        // Check sum of balances
        List<Account> accounts = accountDAO.findByUid(targetUid);
        double totalBalance = 0;
        for (Account acc : accounts) {
            totalBalance += acc.getBalance();
        }

        // Floating point bounds logic
        if (Math.abs(totalBalance) > 0.001) {
            throw new IllegalStateException("Strict Balance Block: Account balance sum (₹" + totalBalance + ") is not 0.00. Cannot delete user. User must transfer or withdraw funds out.");
        }

        // Approved and 0 balance -> execute Archival
        adminDAO.approveAndArchive(targetUid);
        System.out.println("User " + targetUid + " deleted successfully. Information permanently archived.");
    }

    public void freezeAccount(User adminSession, String targetAcNo) {
        checkAdminAccess(adminSession);
        if (accountDAO.updateStatus(targetAcNo, "BLOCKED")) {
            System.out.println("Account " + targetAcNo + " has been blocked.");
        } else {
            throw new RuntimeException("Failed to block account.");
        }
    }

    public User viewUserDetails(User adminSession, String targetUid) {
        checkAdminAccess(adminSession);
        User target = userDAO.findById(targetUid);
        if (target == null) throw new IllegalArgumentException("User not found.");
        return target;
    }

    public void viewLoginHistory(User adminSession, String targetUid) {
        checkAdminAccess(adminSession);
        List<String> logins = adminDAO.getLoginHistory(targetUid);
        System.out.println("--- Login History for UID: " + targetUid + " ---");
        if (logins.isEmpty()) {
            System.out.println("No logins recorded.");
        } else {
            for (String ts : logins) {
                System.out.println("Logged in at: " + ts);
            }
        }
    }

    public void viewDeletedUsers(User adminSession) {
        checkAdminAccess(adminSession);
        List<String> records = adminDAO.getDeletedUsersRecords();
        System.out.println("--- Archived / Deleted Users ---");
        if (records.isEmpty()) {
            System.out.println("No deleted records found.");
        } else {
            for (String rec : records) {
                System.out.println(rec);
            }
            System.out.println("--------------------------------");
        }
    }
}
