package com.example.payflow.Entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String senderUpi;
    private String receiverUpi;
    private Double amount;

    private LocalDateTime time;

    // Getter for id
    public Long getId() {
        return id;
    }

    // Setter for id
    public void setId(Long id) {
        this.id = id;
    }

    // Getter for senderUpi
    public String getSenderUpi() {
        return senderUpi;
    }

    // Setter for senderUpi
    public void setSenderUpi(String senderUpi) {
        this.senderUpi = senderUpi;
    }

    // Getter for receiverUpi
    public String getReceiverUpi() {
        return receiverUpi;
    }

    // Setter for receiverUpi
    public void setReceiverUpi(String receiverUpi) {
        this.receiverUpi = receiverUpi;
    }

    // Getter for amount
    public Double getAmount() {
        return amount;
    }

    // Setter for amount
    public void setAmount(Double amount) {
        this.amount = amount;
    }

    // Getter for time
    public LocalDateTime getTime() {
        return time;
    }

    // Setter for time
    public void setTime(LocalDateTime time) {
        this.time = time;
    }
}