package com.bank.entity;

import com.bank.util.ValidationUtils;

public class Account {
    private String acNo;
    private String uid;
    private String acType;
    private double balance;
    private String pin; // stored hashed
    private String status;
    private String uname; // Used for UI display

    public Account() {
    }

    public Account(String acNo, String uid, String acType, double balance, String plainTextPin, String status) {
        this.acNo = acNo;
        this.uid = uid;
        this.acType = acType;
        this.balance = balance;
        this.status = status;
        setPlainTextPin(plainTextPin);
    }

    public String getAcNo() {
        return acNo;
    }

    public void setAcNo(String acNo) {
        this.acNo = acNo; // Assume already validated/generated
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getAcType() {
        return acType;
    }

    public void setAcType(String acType) {
        this.acType = acType;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String hashedPin) {
        this.pin = hashedPin;
    }

    public void setPlainTextPin(String plainTextPin) {
        if (!ValidationUtils.isValidPin(plainTextPin)) {
            throw new IllegalArgumentException("Invalid PIN: Must be exactly 4 digits.");
        }
        this.pin = ValidationUtils.hashString(plainTextPin);
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUname() {
        return uname;
    }

    public void setUname(String uname) {
        this.uname = uname;
    }

    @Override
    public String toString() {
        return "Account{" +
                "acNo='" + acNo + '\'' +
                ", uname='" + uname + '\'' +
                ", uid='" + uid + '\'' +
                ", acType='" + acType + '\'' +
                ", balance=" + balance +
                ", status='" + status + '\'' +
                '}';
    }
}
