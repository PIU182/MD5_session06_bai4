package vn.banking.transaction.service;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import vn.banking.transaction.client.AccountClient;
import vn.banking.transaction.dto.TransferRequest;
import vn.banking.transaction.dto.TransferResponse;

@Service
public class TransferService {
    private static final Logger log = LoggerFactory.getLogger(TransferService.class);
    private final AccountClient accountClient;

    public TransferService(AccountClient accountClient) {
        this.accountClient = accountClient;
    }

    public TransferResponse validateTransfer(TransferRequest request) {
        if (request.sourceAccountId().equals(request.destinationAccountId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Source and destination must be different");
        }
        String requestId = UUID.randomUUID().toString();
        accountClient.verifyAccount(request.sourceAccountId(), "Source", requestId);
        accountClient.verifyAccount(request.destinationAccountId(), "Destination", requestId);
        // Exercise scope: verify accounts only. Do not debit/credit or claim a completed transfer.
        log.info("[requestId={}] Transfer validation successful; no balances changed", requestId);
        return new TransferResponse(requestId, request.sourceAccountId(), request.destinationAccountId(),
                request.amount(), "VALIDATED", "Accounts verified; no money transferred");
    }
}
