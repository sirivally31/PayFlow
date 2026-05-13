package com.example.payflow.Entity;
import jakarta.persistence.*;
import lombok.Data;

@Entity // Tells Java this is a database table
@Data   // Automatically handles Getters/Setters
@Table(name = "users")
public class User {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private String upiId;      // user@okaxis
        private String phoneNumber;
        private String pin;
        private Double balance = 0.0;
}
