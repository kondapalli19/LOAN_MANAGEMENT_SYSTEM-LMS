package com.loan.loan_management.model.search;

import com.loan.loan_management.validation.SortDirection;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SearchAndSortRequest {

    @Min(value = 0, message = "Page must be 0 or greater.")
    private int page = 0;

    @Min(value = 0, message = "Page must be 0 or greater.")
    private int size = 10;

    private String search = "";
    private String sortBy = "createdDate";

    @SortDirection(message = "Page must be 0 or greater.")
    private String sortDir = "desc";
    private String status;
    private String verificationStatus;
}
