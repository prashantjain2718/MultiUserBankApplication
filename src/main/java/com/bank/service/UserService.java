package com.bank.service;

import com.bank.dao.UserDAO;
import com.bank.entity.Role;
import com.bank.entity.User;
import com.bank.util.ValidationUtils;

import java.util.Random;

public class UserService {
    private final UserDAO userDAO = new UserDAO();
    private final Random random = new Random();

    public User registerUser(String uname, String password, String mobileNo, String firstName, String lastName) {
        if (!ValidationUtils.isValidMobile(mobileNo)) {
            throw new IllegalArgumentException("Invalid mobile number format.");
        }

        String uid;
        do {
            uid = String.format("%06d", random.nextInt(1000000));
        } while (userDAO.findById(uid) != null);

        String hashedPassword = ValidationUtils.hashString(password);

        User newUser = new User(uid, uname, hashedPassword, mobileNo, Role.CUSTOMER, "ACTIVE");
        newUser.setFirstName(firstName);
        newUser.setLastName(lastName);
        
        if (userDAO.save(newUser)) {
            return newUser;
        } else {
            throw new RuntimeException("Failed to register user. Username might already exist.");
        }
    }

    public User loginUser(String uname, String rawPassword) {
        User user = userDAO.findByUname(uname);
        if (user != null) {
            String hashedInput = ValidationUtils.hashString(rawPassword);
            if (user.getPassword().equals(hashedInput)) {
                if ("PENDING_DELETION".equals(user.getStatus())) {
                    throw new IllegalStateException("Your account is pending deletion and cannot be accessed.");
                }
                userDAO.logLogin(user.getUid()); // Requirement: log immediately
                return user;
            }
        }
        return null; // Login failed
    }

    public User checkUserDetails(User sessionUser) {
        return userDAO.findById(sessionUser.getUid());
    }

    public void requestAccountDeletion(User sessionUser, String rawPassword) {
        User freshDbState = userDAO.findById(sessionUser.getUid());
        if (!freshDbState.getPassword().equals(ValidationUtils.hashString(rawPassword))) {
            throw new SecurityException("Invalid password. Deletion request aborted.");
        }
        
        if (userDAO.requestDeletion(sessionUser.getUid())) {
            sessionUser.setStatus("PENDING_DELETION");
        } else {
            throw new RuntimeException("Failed to flag account for deletion.");
        }
    }
}
