package com.loan.loan_management.security;

import com.loan.loan_management.auth.entity.User;
import com.loan.loan_management.auth.repository.UserRepository;
import com.loan.loan_management.repository.LoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component("loanSecurity")
@RequiredArgsConstructor
public class LoanSecurity {

    private final LoanRepository loanRepository;
    private final UserRepository userRepository;

    public boolean isOwner(Long loanId) {

        if (loanId == null) {
            return false;
        }

        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        Long currentUserId = userRepository.findByUsername(username)
                .map(User::getId)
                .orElse(null);

        if (currentUserId == null) {
            return false;
        }

        return loanRepository.findById(loanId)
                .map(loan -> loan.getUserId().equals(currentUserId))
                .orElse(false);
    }

    public boolean isCurrentUser(Long userId) {

        if (userId == null) {
            return false;
        }

        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByUsername(username)
                .map(User::getId)
                .map(currentUserId ->
                        Objects.equals(currentUserId, userId))
                .orElse(false);
    }
}