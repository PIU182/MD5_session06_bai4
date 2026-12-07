package vn.banking.transaction.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import vn.banking.transaction.dto.AccountResponse;

@Component
public class AccountClient {
    private static final Logger log = LoggerFactory.getLogger(AccountClient.class);
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public AccountClient(RestTemplate restTemplate, @Value("${account.service.url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public void verifyAccount(Long accountId, String role, String requestId) {
        String url = baseUrl + "/api/accounts/" + accountId;
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Request-ID", requestId);
        log.info("[requestId={}] GET {}", requestId, url);
        try {
            AccountResponse account = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<Void>(headers), AccountResponse.class).getBody();
            if (account == null || !accountId.equals(account.id())) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Account Service returned invalid data");
            }
            log.info("[requestId={}] {} account verified: id={}", requestId, role, accountId);
        } catch (HttpClientErrorException.NotFound e) {
            log.warn("[requestId={}] {} account not found: id={}", requestId, role, accountId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, role + " account not found");
        } catch (ResourceAccessException e) {
            log.warn("[requestId={}] Account Service unavailable", requestId);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Account Service unavailable");
        } catch (RestClientException e) {
            log.warn("[requestId={}] Account Service returned an error", requestId);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Account Service returned an error");
        }
    }
}
