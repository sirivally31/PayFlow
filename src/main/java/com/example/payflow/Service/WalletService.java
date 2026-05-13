package com.example.payflow.Service;

import com.example.payflow.Entity.User;
import com.example.payflow.Entity.Transaction;
import com.example.payflow.Repository.UserRepository;
import com.example.payflow.Repository.TransactionRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class WalletService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    // Register user
    public User register(User user) {
        if (userRepository.findByUpiId(user.getUpiId()).isPresent()) {
            throw new RuntimeException("UPI already exists");
        }
        user.setBalance(0.0);
        return userRepository.save(user);
    }

    // Login
    public User login(String upiId, String pin) {
        return userRepository.findByUpiId(upiId)
                .filter(u -> u.getPin().equals(pin))
                .orElseThrow(() -> new RuntimeException("Invalid UPI or PIN"));
    }

    // Add money
    public Double addMoney(String upiId, Double amount) {
        User user = userRepository.findByUpiId(upiId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setBalance(user.getBalance() + amount);
        userRepository.save(user);
        return user.getBalance();
    }

    // Send money
    public String sendMoney(String senderUpi, String receiverUpi, Double amount) {
        if (senderUpi.equals(receiverUpi)) {
            throw new RuntimeException("Cannot send money to yourself");
        }

        User sender = userRepository.findByUpiId(senderUpi)
                .orElseThrow(() -> new RuntimeException("Sender not found"));
        User receiver = userRepository.findByUpiId(receiverUpi)
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        if (sender.getBalance() < amount) {
            throw new RuntimeException("Insufficient balance");
        }

        // 1. Update User Balances
        sender.setBalance(sender.getBalance() - amount);
        receiver.setBalance(receiver.getBalance() + amount);
        userRepository.save(sender);
        userRepository.save(receiver);

        // 2. Create and Save the Transaction record
        Transaction transaction = new Transaction();
        transaction.setSenderUpi(senderUpi);
        transaction.setReceiverUpi(receiverUpi);
        transaction.setAmount(amount);
        transaction.setTime(LocalDateTime.now());

        transactionRepository.save(transaction);

        return "Transaction successful";
    }

    // Get all users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Transaction history
    public List<Transaction> getTransactionHistory(String upiId) {
        List<Transaction> userTransactions = new ArrayList<>();
        userTransactions.addAll(transactionRepository.findBySenderUpi(upiId));
        userTransactions.addAll(transactionRepository.findByReceiverUpi(upiId));
        return userTransactions;
    }
}