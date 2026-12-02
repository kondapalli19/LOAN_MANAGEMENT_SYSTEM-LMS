package com.loan.loan_management.util;

import com.loan.loan_management.model.Loan.LoanRequest;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class IdempotencyHashUtil {

    private IdempotencyHashUtil() {
    }

    public static String generateHash(final LoanRequest request) {

        String data = String.format(
                "%d|%s|%d",
                request.getUserId(),
                request.getLoanAmount().stripTrailingZeros().toPlainString(),
                request.getTenureMonths()
        );

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    data.getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }

            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 algorithm not available", e
            );
        }
    }
}