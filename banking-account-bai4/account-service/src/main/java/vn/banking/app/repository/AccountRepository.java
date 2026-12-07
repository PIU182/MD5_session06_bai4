package vn.banking.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.banking.app.entity.Account;

public interface AccountRepository extends JpaRepository<Account, Long> {
    boolean existsByAccountNumber(String accountNumber);
}
