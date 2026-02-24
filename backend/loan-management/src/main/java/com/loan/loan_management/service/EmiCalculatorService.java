package com.loan.loan_management.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

@Service
public class EmiCalculatorService {

    private static final MathContext MC = new MathContext(10, RoundingMode.HALF_UP);

    public BigDecimal calculateEmi(BigDecimal principal,
                                   BigDecimal annualInterestRate,
                                   int tenureMonths) {

        if (principal == null || annualInterestRate == null || tenureMonths <= 0) {
            throw new IllegalArgumentException("Invalid loan parameters");
        }

        // monthly interest rate = annual / (12 * 100)
        BigDecimal monthlyRate = annualInterestRate
                .divide(BigDecimal.valueOf(12 * 100), MC);

        // (1 + R)^N
        BigDecimal onePlusRPowerN =
                (BigDecimal.ONE.add(monthlyRate)).pow(tenureMonths, MC);

        // numerator = P * R * (1+R)^N
        BigDecimal numerator = principal
                .multiply(monthlyRate, MC)
                .multiply(onePlusRPowerN, MC);

        // denominator = (1+R)^N - 1
        BigDecimal denominator =
                onePlusRPowerN.subtract(BigDecimal.ONE, MC);

        BigDecimal emi = numerator.divide(denominator, 2, RoundingMode.HALF_UP);

        return emi;
    }


}
