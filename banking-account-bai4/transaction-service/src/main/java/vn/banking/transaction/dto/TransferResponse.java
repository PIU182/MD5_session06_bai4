package vn.banking.transaction.dto;

import java.math.BigDecimal;

public record TransferResponse(String requestId, Long sourceAccountId, Long destinationAccountId,
                               BigDecimal amount, String status, String message) {}
