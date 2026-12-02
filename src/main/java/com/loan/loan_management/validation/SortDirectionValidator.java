package com.loan.loan_management.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class SortDirectionValidator implements ConstraintValidator<SortDirection, String> {

    @Override
    public boolean isValid(final String value, final ConstraintValidatorContext context) {
        return value == null || value.isBlank() || "asc".equalsIgnoreCase(value) || "desc".equalsIgnoreCase(value);
    }
}
