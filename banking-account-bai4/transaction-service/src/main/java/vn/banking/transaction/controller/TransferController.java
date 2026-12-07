package vn.banking.transaction.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.banking.transaction.dto.TransferRequest;
import vn.banking.transaction.dto.TransferResponse;
import vn.banking.transaction.service.TransferService;

@RestController
@RequestMapping("/api/transactions")
public class TransferController {
    private final TransferService service;

    public TransferController(TransferService service) {
        this.service = service;
    }

    @PostMapping("/transfer")
    public TransferResponse transfer(@Valid @RequestBody TransferRequest request) {
        return service.validateTransfer(request);
    }
}
