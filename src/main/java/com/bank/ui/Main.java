package com.bank.ui;

import com.bank.entity.Role;
import com.bank.entity.User;
import com.bank.service.AccountService;
import com.bank.service.AdminService;
import com.bank.service.TransactionService;
import com.bank.service.UserService;

import java.util.Scanner;

public class Main {
    private static User loggedInUser = null;
    private static final Scanner scanner = new Scanner(System.in);
    
    private static final UserService userService = new UserService();
    private static final AccountService accountService = new AccountService();
    private static final TransactionService transactionService = new TransactionService();
    private static final AdminService adminService = new AdminService();

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("  Welcome to MultiUserBankApplication");
        System.out.println("=========================================");

        while (true) {
            try {
                if (loggedInUser == null) {
                    showLoginMenu();
                } else if (loggedInUser.getRole() == Role.CUSTOMER) {
                    showCustomerMenu();
                } else if (loggedInUser.getRole() == Role.ADMIN) {
                    showAdminMenu();
                }
            } catch (Exception e) {
                System.out.println("\n[ERROR] " + e.getMessage() + "\n");
            }
        }
    }

    private static void showLoginMenu() {
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Exit");
        System.out.print("Select an option: ");
        
        String option = scanner.nextLine();
        
        switch (option) {
            case "1":
                System.out.print("Username: ");
                String uname = scanner.nextLine();
                System.out.print("Password: ");
                String pass = scanner.nextLine();
                User user = userService.loginUser(uname, pass);
                if (user != null) {
                    loggedInUser = user;
                    System.out.println("\nLogin Successful. Welcome!");
                } else {
                    System.out.println("\nInvalid credentials or account inactive.");
                }
                break;
            case "2":
                System.out.print("First Name: ");
                String fName = scanner.nextLine();
                System.out.print("Last Name: ");
                String lName = scanner.nextLine();
                System.out.print("Desired Username: ");
                String regName = scanner.nextLine();
                System.out.print("Password: ");
                String regPass = scanner.nextLine();
                System.out.print("Mobile Number (10 digits): ");
                String mobile = scanner.nextLine();
                User newUser = userService.registerUser(regName, regPass, mobile, fName, lName);
                System.out.println("\nRegistration Successful! Your UID is " + newUser.getUid() + ". You can now login.");
                break;
            case "3":
                System.out.println("Exiting system. Goodbye!");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid option.");
        }
    }

    private static void showCustomerMenu() {
        System.out.println("\n--- OPTION MENU (" + loggedInUser.getUname() + ") ---");
        System.out.println("1. View Profile Details");
        System.out.println("2. Create New Account");
        System.out.println("3. Check Account Balance");
        System.out.println("4. Transfer Money");
        System.out.println("5. Print Statement");
        System.out.println("6. Close Account");
        System.out.println("7. Request Profile Deletion");
        System.out.println("0. Logout");
        System.out.print("Select an option: ");

        String option = scanner.nextLine();

        switch (option) {
            case "1":
                System.out.println(userService.checkUserDetails(loggedInUser));
                java.util.List<com.bank.entity.Account> userAccounts = accountService.getAccounts(loggedInUser);
                if (userAccounts.isEmpty()) {
                    System.out.println("No open accounts.");
                } else {
                    System.out.println("--- Your Accounts ---");
                    for (com.bank.entity.Account a : userAccounts) {
                        System.out.println(a);
                    }
                }
                break;
            case "2":
                System.out.print("Account Type (Saving/Current): ");
                String type = scanner.nextLine();
                System.out.print("Initial Deposit Amount: ");
                double amt = Double.parseDouble(scanner.nextLine());
                System.out.print("Set 4-Digit PIN: ");
                String pin = scanner.nextLine();
                System.out.println("Account created! Ac No: " + accountService.createAccount(loggedInUser, type, pin, amt).getAcNo());
                break;
            case "3":
                System.out.print("Account Number: ");
                System.out.println("Balance: " + accountService.checkBalance(loggedInUser, scanner.nextLine()));
                break;
            case "4":
                System.out.print("From Account Number: ");
                String fAcNo = scanner.nextLine();
                System.out.print("To Account Number: ");
                String tAcNo = scanner.nextLine();
                System.out.print("Transfer Amount: ");
                double tAmt = Double.parseDouble(scanner.nextLine());
                System.out.print("Enter PIN: ");
                String tPin = scanner.nextLine();
                transactionService.transfer(loggedInUser, fAcNo, tAcNo, tAmt, tPin);
                System.out.println("Transfer Successful.");
                break;
            case "5":
                System.out.print("Account Number: ");
                String sAcNo = scanner.nextLine();
                transactionService.printStatement(loggedInUser, sAcNo);
                break;
            case "6":
                System.out.print("Account Number to Close: ");
                accountService.closeAccount(loggedInUser, scanner.nextLine());
                System.out.println("Account closed.");
                break;
            case "7":
                System.out.println("WARNING: Deletion requires zero balance across all accounts.");
                System.out.print("Verify Password: ");
                String checkPass = scanner.nextLine();
                userService.requestAccountDeletion(loggedInUser, checkPass);
                System.out.println("Profile marked for deletion. You will be logged out.");
                loggedInUser = null;
                break;
            case "0":
                loggedInUser = null;
                System.out.println("Logged out.");
                break;
            default:
                System.out.println("Invalid option.");
        }
    }

    private static void showAdminMenu() {
        System.out.println("\n--- ADMIN MENU (" + loggedInUser.getUname() + ") ---");
        System.out.println("1. View Pending Deletion Requests");
        System.out.println("2. Process Deletion Request");
        System.out.println("3. Freeze Account");
        System.out.println("4. View User Login History");
        System.out.println("5. View User Details");
        System.out.println("6. Deposit Cash to Target Account");
        System.out.println("7. Withdraw Cash from Target Account");
        System.out.println("8. View Deleted Users Records");
        System.out.println("0. Logout");
        System.out.print("Select an option: ");

        String option = scanner.nextLine();

        switch (option) {
            case "1":
                adminService.listPendingDeletions(loggedInUser);
                break;
            case "2":
                System.out.print("Target UID to Process: ");
                String targetUid = scanner.nextLine();
                System.out.print("Approve Deletion? (Y/N): ");
                boolean approved = scanner.nextLine().trim().equalsIgnoreCase("Y");
                adminService.processDeletionRequest(loggedInUser, targetUid, approved);
                break;
            case "3":
                System.out.print("Target AC_No to Freeze: ");
                adminService.freezeAccount(loggedInUser, scanner.nextLine());
                break;
            case "4":
                System.out.print("Target UID: ");
                adminService.viewLoginHistory(loggedInUser, scanner.nextLine());
                break;
            case "5":
                System.out.print("Target UID: ");
                System.out.println(adminService.viewUserDetails(loggedInUser, scanner.nextLine()));
                break;
            case "6":
                System.out.print("Target Account Number: ");
                String dAcNo = scanner.nextLine();
                if (!transactionService.accountExists(dAcNo)) {
                    System.out.println("[ERROR] Account not found. Aborting deposit.");
                    break;
                }
                System.out.print("Deposit Amount: ");
                double dAmt = Double.parseDouble(scanner.nextLine());
                transactionService.deposit(loggedInUser, dAcNo, dAmt);
                System.out.println("System Cash Deposit Successful.");
                break;
            case "7":
                System.out.print("Target Account Number: ");
                String wAcNo = scanner.nextLine();
                if (!transactionService.accountExists(wAcNo)) {
                    System.out.println("[ERROR] Account not found. Aborting withdrawal.");
                    break;
                }
                System.out.print("Withdrawal Amount: ");
                double wAmt = Double.parseDouble(scanner.nextLine());
                transactionService.withdraw(loggedInUser, wAcNo, wAmt);
                System.out.println("System Cash Withdrawal Successful.");
                break;
            case "8":
                adminService.viewDeletedUsers(loggedInUser);
                break;
            case "0":
                loggedInUser = null;
                System.out.println("Logged out.");
                break;
            default:
                System.out.println("Invalid option.");
        }
    }
}
