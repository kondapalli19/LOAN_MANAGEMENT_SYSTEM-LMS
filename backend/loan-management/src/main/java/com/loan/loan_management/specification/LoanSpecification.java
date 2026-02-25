package com.loan.loan_management.specification;

import com.loan.loan_management.entity.LoanEntity;
import com.loan.loan_management.entity.LoanStatus;
import org.springframework.data.jpa.domain.Specification;

public class LoanSpecification {

    public static Specification<LoanEntity> hasUserId(Long userId) {
        return (root, query, cb) ->
                userId == null ? null : cb.equal(root.get("userId"), userId);
    }

    public static Specification<LoanEntity> hasStatus(LoanStatus status) {
        return (root, query, cb) ->
                status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<LoanEntity> isActive(Boolean active) {
        return (root, query, cb) ->
                active == null ? null : cb.equal(root.get("active"), active);
    }
}