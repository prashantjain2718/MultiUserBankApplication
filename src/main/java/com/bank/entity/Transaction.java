package com.bank.entity;

import java.sql.Timestamp;

public class Transaction {
    private String tid;
    private String acNo;
    private Timestamp timestamp;
    private double amount;
    private String crDr;
    private String sender;
    private String receiver;
    private String senderName;
    private String receiverName;

    public Transaction() {
    }

    public Transaction(String tid, String acNo, Timestamp timestamp, double amount, String crDr, String sender, String receiver, String senderName, String receiverName) {
        this.tid = tid;
        this.acNo = acNo;
        this.timestamp = timestamp;
        this.amount = amount;
        this.crDr = crDr;
        this.sender = sender;
        this.receiver = receiver;
        this.senderName = senderName;
        this.receiverName = receiverName;
    }

    public String getTid() { return tid; }
    public void setTid(String tid) { this.tid = tid; }

    public String getAcNo() { return acNo; }
    public void setAcNo(String acNo) { this.acNo = acNo; }

    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCrDr() { return crDr; }
    public void setCrDr(String crDr) { this.crDr = crDr; }

    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }

    public String getReceiver() { return receiver; }
    public void setReceiver(String receiver) { this.receiver = receiver; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    @Override
    public String toString() {
        return "Transaction{" +
                "tid='" + tid + '\'' +
                ", acNo='" + acNo + '\'' +
                ", timestamp=" + timestamp +
                ", amount=" + amount +
                ", crDr='" + crDr + '\'' +
                ", sender='" + sender + '\'' +
                ", receiver='" + receiver + '\'' +
                '}';
    }
}
