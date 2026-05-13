package com.example.payflow.Repository;
import com.example.payflow.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

    public interface UserRepository extends JpaRepository<User, Long> {
        Optional<User> findByUpiId(String upiId); // Custom search
    }
