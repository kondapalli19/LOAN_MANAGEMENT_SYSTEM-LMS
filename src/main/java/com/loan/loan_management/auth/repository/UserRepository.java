package com.loan.loan_management.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.loan.loan_management.auth.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}