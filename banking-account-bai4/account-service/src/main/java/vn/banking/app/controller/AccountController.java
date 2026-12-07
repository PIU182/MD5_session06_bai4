package vn.banking.app.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import vn.banking.app.dto.AccountResponse;
import vn.banking.app.dto.CreateAccountRequest;
import vn.banking.app.service.AccountService;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private static final Logger log = LoggerFactory.getLogger(AccountController.class);
    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody CreateAccountRequest request) {
        AccountResponse response = service.create(request);
        return ResponseEntity.created(URI.create("/api/accounts/" + response.id())).body(response);
    }

    @GetMapping("/{id}")
    public AccountResponse getById(@PathVariable Long id,
            @RequestHeader(value = "X-Request-ID", required = false) String requestId) {
        String trace = requestId != null && requestId.matches("[a-fA-F0-9-]{36}")
                ? requestId : "direct";
        log.info("[requestId={}] GET /api/accounts/{}", trace, id);
        AccountResponse response = service.getById(id);
        log.info("[requestId={}] Account found: id={}", trace, id);
        return response;
    }

    @GetMapping
    public List<AccountResponse> findAll() {
        return service.findAll();
    }
}
