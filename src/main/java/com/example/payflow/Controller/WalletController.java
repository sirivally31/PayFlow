package com.example.payflow.Controller;

import com.example.payflow.Entity.User;
import com.example.payflow.Service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.payflow.Entity.Transaction;
import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/wallet")
public class WalletController {

    @Autowired
    private WalletService walletService;

    // Register user
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        try {
            return ResponseEntity.ok(walletService.register(user));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam String upiId,
                                   @RequestParam String pin) {
        try {
            return ResponseEntity.ok(walletService.login(upiId, pin));
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }

    // Add money
    @PostMapping("/addMoney")
    public ResponseEntity<?> addMoney(@RequestParam String upiId,
                                      @RequestParam Double amount) {
        try {
            return ResponseEntity.ok(walletService.addMoney(upiId, amount));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Send money
    @PostMapping("/sendMoney")
    public ResponseEntity<String> sendMoney(@RequestParam String senderUpi,
                                            @RequestParam String receiverUpi,
                                            @RequestParam Double amount) {
        try {
            String result = walletService.sendMoney(senderUpi, receiverUpi, amount);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get all users
    @GetMapping("/users")
    public List<User> getAllUsers() {
        return walletService.getAllUsers();
    }

    @GetMapping("/transactions")
    public List<Transaction> getTransactions(@RequestParam String upiId) {
        return walletService.getTransactionHistory(upiId);
    }
}