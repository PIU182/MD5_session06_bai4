package vn.banking.app.dto;

import java.math.BigDecimal;
import vn.banking.app.entity.Account;

public record AccountResponse(Long id, String accountNumber, String ownerName, BigDecimal balance) {
    public static AccountResponse from(Account account) {
        return new AccountResponse(account.getId(), account.getAccountNumber(), account.getOwnerName(), account.getBalance());
    }
}
