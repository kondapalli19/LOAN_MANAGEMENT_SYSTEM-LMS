package com.loan.loan_management.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String store(Long loanId, MultipartFile file);
}
