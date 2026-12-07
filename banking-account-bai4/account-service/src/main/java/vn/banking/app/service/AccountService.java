package vn.banking.app.service;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import vn.banking.app.dto.AccountResponse;
import vn.banking.app.dto.CreateAccountRequest;
import vn.banking.app.entity.Account;
import vn.banking.app.repository.AccountRepository;

@Service
@Transactional(readOnly = true)
public class AccountService {
    private final AccountRepository repository;

    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public AccountResponse create(CreateAccountRequest request) {
        if (repository.existsByAccountNumber(request.accountNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Số tài khoản đã tồn tại");
        }
        Account account = new Account(request.accountNumber(), request.ownerName().strip());
        // Flush to enforce the database uniqueness constraint before returning.
        return AccountResponse.from(repository.saveAndFlush(account));
    }

    public AccountResponse getById(Long id) {
        return repository.findById(id)
                .map(AccountResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản"));
    }

    public List<AccountResponse> findAll() {
        return repository.findAll(Sort.by("id")).stream().map(AccountResponse::from).toList();
    }
}
