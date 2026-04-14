package com.bank.entity;

import java.sql.Timestamp;

public class User {
    private String uid;
    private String uname;
    private String password;
    private String mobileNo;
    private Role role;
    private String status;
    private Timestamp deletionRequestedAt;
    
    // Virtual mapping for User_Name purely for application ease
    private String firstName;
    private String lastName;

    public User() {
    }

    public User(String uid, String uname, String password, String mobileNo, Role role, String status) {
        this.uid = uid;
        this.uname = uname;
        this.password = password;
        this.mobileNo = mobileNo;
        this.role = role;
        this.status = status;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    
    public String getUname() { return uname; }
    public void setUname(String uname) { this.uname = uname; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getMobileNo() { return mobileNo; }
    public void setMobileNo(String mobileNo) { this.mobileNo = mobileNo; }
    
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getDeletionRequestedAt() { return deletionRequestedAt; }
    public void setDeletionRequestedAt(Timestamp deletionRequestedAt) { this.deletionRequestedAt = deletionRequestedAt; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    @Override
    public String toString() {
        return "User{" +
                "uid='" + uid + '\'' +
                ", uname='" + uname + '\'' +
                ", Name='" + firstName + " " + lastName + '\'' +
                ", mobileNo='" + mobileNo + '\'' +
                ", role=" + role +
                ", status='" + status + '\'' +
                (deletionRequestedAt != null ? ", DeleteReq=" + deletionRequestedAt : "") +
                '}';
    }
}
