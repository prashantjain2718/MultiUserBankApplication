package com.bank.entity;

import java.sql.Timestamp;

public class StatementDTO {
    private String tid;
    private Timestamp timestamp;
    private double amount;
    private String crDr;
    private String senderName;
    private String receiverName;
    private String senderAcNo;
    private String receiverAcNo;

    public StatementDTO(String tid, Timestamp timestamp, double amount, String crDr, String senderName, String receiverName, String senderAcNo, String receiverAcNo) {
        this.tid = tid;
        this.timestamp = timestamp;
        this.amount = amount;
        this.crDr = crDr;
        this.senderName = senderName;
        this.receiverName = receiverName;
        this.senderAcNo = senderAcNo;
        this.receiverAcNo = receiverAcNo;
    }

    public String getTid() { return tid; }
    public Timestamp getTimestamp() { return timestamp; }
    public double getAmount() { return amount; }
    public String getCrDr() { return crDr; }
    public String getSenderName() { return senderName; }
    public String getReceiverName() { return receiverName; }
    public String getSenderAcNo() { return senderAcNo; }
    public String getReceiverAcNo() { return receiverAcNo; }
}
