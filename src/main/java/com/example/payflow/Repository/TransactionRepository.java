package com.example.payflow.Repository;
import java.util.List;

import com.example.payflow.Entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findBySenderUpi(String senderUpi);

    List<Transaction> findByReceiverUpi(String receiverUpi);

}