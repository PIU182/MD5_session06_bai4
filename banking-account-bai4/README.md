# Bài 4 – Giao tiếp nội bộ trong hệ thống ngân hàng

## 1. Nội dung bài làm

Kế thừa source Account Service của Bài 3, giữ PostgreSQL 16, database `banking_db`, volume `pg-data`, mạng `banking-network`, và tên Compose project `banking-compose-bai1`. Thêm project Spring Boot `transaction-service`, dùng Java 17, Maven, Spring Web và Validation. Account Service vẫn quản lý database; Transaction Service không kết nối DB trực tiếp.

Bài này kiểm tra luồng yêu cầu chuyển tiền: xác minh tài khoản nguồn (bắt buộc theo đề), tài khoản đích (kiểm tra bổ sung), ID khác nhau, số tiền dương và tối đa 2 chữ số thập phân. Trả `VALIDATED` nếu hợp lệ. **Không chuyển tiền thật, không thay đổi số dư, không ghi giao dịch.** Muốn làm chuyển tiền thực tế phải bổ sung kiểm tra số dư, cập nhật debit/credit nguyên tử, chống xử lý trùng, bảo mật và kiểm toán. Đây là phạm vi mô phỏng nghiệp vụ của bài giao tiếp HTTP, không phải hệ thống ngân hàng production.

```text
Postman --> localhost:8081 --> transaction-service
                                      |
                            RestTemplate HTTP GET
                            http://account-service:8080/api/accounts/{id}
                                      |
                               account-service --> core-db:5432
                                                        |
                                                      pg-data
```

Cả 3 service cùng nằm trong `banking-network`. PostgreSQL không publish cổng 5432. Account Service có cổng 8080, Transaction Service có cổng 8081.

## 2. Cấu trúc dự án

```text
banking-account-bai4/
├── account-service/
│   ├── src/main/java/vn/banking/app/
│   ├── src/main/resources/application.properties
│   ├── pom.xml
│   └── Dockerfile
├── transaction-service/
│   ├── src/main/java/vn/banking/transaction/
│   │   ├── client/AccountClient.java
│   │   ├── config/RestTemplateConfig.java
│   │   ├── controller/TransferController.java
│   │   ├── dto/
│   │   ├── exception/ApiExceptionHandler.java
│   │   ├── service/TransferService.java
│   │   └── TransactionApplication.java
│   ├── src/main/resources/application.properties
│   ├── pom.xml
│   └── Dockerfile
├── docker-compose.yml
├── .env.example
├── .gitignore
├── AccountService.postman_collection.json
├── TransactionService.postman_collection.json
└── README.md
```

## 3. Các file quan trọng

- `RestTemplateConfig.java`: tạo bean RestTemplate với connect timeout 3 giây, read timeout 5 giây.
- `AccountClient.java`: lấy URL từ biến `ACCOUNT_SERVICE_URL`, gửi GET qua DNS nội bộ, kiểm tra ID trả về; phân biệt lỗi 404, lỗi mạng và lỗi phản hồi upstream.
- `TransferService.java`: kiểm tra nguồn trước, sau đó đích; trả `VALIDATED`. Hai lần gọi sử dụng cùng `requestId` UUID.
- `AccountController.java` (Account Service): giữ nguyên API cũ, bổ sung log ID tài khoản và `X-Request-ID`, giúp đối chiếu giữa hai service.
- `docker-compose.yml`: tự build hai ứng dụng, chờ database healthy rồi chờ Account Service healthy, dùng lại volume `pg-data`.

## 4. Khởi chạy (IntelliJ IDEA Ultimate / Ubuntu WSL)

1. Giải nén, mở thư mục gốc trong IntelliJ. Hai thư mục con là hai Maven project độc lập; có thể mở riêng `pom.xml` hoặc add as Maven Project. Không cần khởi tạo lại qua Spring Initializr.
2. Bật Docker Desktop và WSL integration nếu dùng WSL. Mở Terminal tại thư mục gốc chứa Compose.
3. Nếu Bài 3 có file `.env` với mật khẩu riêng, sao chép file đó vào thư mục Bài 4 (không commit). Nếu không, mặc định local dùng `123456`. Giữ nguyên mật khẩu database đã dùng ở Bài 3. Kiểm tra volume cũ bằng `docker volume inspect pg-data`; nếu chưa tồn tại thì Compose sẽ tạo volume mới, không có dữ liệu cũ. Nếu chỉ mới làm Bài 2 thì làm bước chuyển volume trong README Bài 3 trước.
4. Nếu Bài 3 đang chạy, dừng bằng `docker compose down` tại thư mục Bài 3 (không thêm `-v`).
5. Từ thư mục Bài 4:

```bash
docker compose config --quiet
docker compose up -d --build
docker compose ps
docker compose logs --tail=60 account-service transaction-service
```

Kết quả mong đợi: `core-db` và `account-service` healthy, `transaction-service` Up. Chờ log `Started TransactionApplication` rồi test. Dockerfile tự build JAR nên không cần chạy Maven trước. Nếu build chậm, Docker cần tải image và Maven dependencies lần đầu.

## 5. Kiểm thử Postman

Import `TransactionService.postman_collection.json`. Chạy 2 request Setup trước: chúng tạo hai tài khoản mới, tự lưu ID vào collection variables và sinh số tài khoản mới mỗi lần chạy. Hoặc dùng tài khoản cũ thông qua `GET http://localhost:8080/api/accounts` rồi thay ID thủ công.

### Tạo tài khoản (nếu chưa có)

`POST http://localhost:8080/api/accounts`, Body > raw > JSON:

```json
{"accountNumber":"1000000001","ownerName":"Nguyen Van An"}
```

Nếu đã tồn tại, GET danh sách để lấy ID; không cần tạo trùng. Tạo thêm tài khoản đích:

```json
{"accountNumber":"1000000002","ownerName":"Tran Thi Binh"}
```

### Kiểm tra yêu cầu chuyển tiền

`POST http://localhost:8081/api/transactions/transfer`, Body > raw > JSON:

```json
{"sourceAccountId":1,"destinationAccountId":2,"amount":50000.00}
```

Thay 1 và 2 bằng ID thật nếu khác. Không cần Authorization cho bài tập local. Kết quả mong đợi HTTP 200:

```json
{
  "requestId":"a4d9e3b1-327d-4c67-a761-273617c15d07",
  "sourceAccountId":1,
  "destinationAccountId":2,
  "amount":50000.00,
  "status":"VALIDATED",
  "message":"Accounts verified; no money transferred"
}
```

UUID thực tế khác mỗi request. Không coi đây là giao dịch đã chuyển tiền thành công.

| Case | Dữ liệu | Kết quả mong đợi |
|---|---|---|
| 1 | Hai tài khoản tồn tại, amount dương | 200, VALIDATED |
| 2 | Nguồn không tồn tại (ID rất lớn chưa có) | 404, Source account not found |
| 3 | Đích không tồn tại | 404, Destination account not found |
| 4 | Số tiền âm | 400 |
| 5 | Hai ID giống nhau | 400 |
| 6 | Thiếu sourceAccountId | 400 |
| 7 | GET lại tài khoản vừa tạo | 200, số dư vẫn bằng 0 |
| 8 (thủ công) | Account Service dừng, gọi lại case 1 | 503 nếu không kết nối được |

Case 8:

```bash
docker compose stop account-service
# Gửi lại case 1 qua Postman, mong đợi 503
docker compose start account-service
# Đợi healthy rồi thử lại case 1
```

Nếu upstream trả lỗi HTTP khác 404 hoặc body không đúng, Transaction Service trả 502.

## 6. Chứng minh giao tiếp liên service

Mở file `transaction-service/src/main/java/vn/banking/transaction/client/AccountClient.java` trong IntelliJ, chụp đoạn `verifyAccount()` có `restTemplate.exchange()`. Có thể chụp thêm biến `ACCOUNT_SERVICE_URL: http://account-service:8080` trong Compose. Lưu `inter_service_code.png`.

Mở terminal theo dõi cả hai service:

```bash
docker compose logs -f --tail=30 transaction-service account-service
```

Gọi case 1 trong Postman, quan sát log có cùng `requestId`. Ví dụ **minh họa kết quả mong đợi** (UUID rút gọn để dễ đọc):

```text
transaction-service | [requestId=...] GET http://account-service:8080/api/accounts/1
account-service     | [requestId=...] GET /api/accounts/1
account-service     | [requestId=...] Account found: id=1
transaction-service | [requestId=...] Source account verified: id=1
transaction-service | [requestId=...] GET http://account-service:8080/api/accounts/2
account-service     | [requestId=...] GET /api/accounts/2
account-service     | [requestId=...] Account found: id=2
transaction-service | [requestId=...] Destination account verified: id=2
transaction-service | [requestId=...] Transfer validation successful; no balances changed
```

Chụp log thật và lưu `inter_service_logs.png`; có thể kèm `transfer_response.png` chụp Postman. Log gắn UUID thật giúp đối chiếu cùng request, không cần IP tĩnh. Thứ tự hiển thị log có thể khác do Docker gom log từ nhiều container.

## 7. Lưu ý và nộp bài

- Không dùng `localhost` cho URL liên service trong Docker; `account-service` là DNS của service.
- Giữ `pg-data` và tránh `docker compose down -v` khi cần giữ dữ liệu.
- Nếu port 8080/8081 bận, dừng dịch vụ đang chiếm cổng trước khi chạy.
- API không có auth và DB dùng mật khẩu local theo Bài 3, không triển khai production.
- Commit source hai service, Compose, README, Postman collection và `.env.example`; không commit `.env` thật.
- Kiểm tra cấu trúc YAML/XML/JSON đã thực hiện; môi trường tạo file không có Docker/Maven nên chưa xác nhận biên dịch hay chạy thật. Không có ảnh log thực tế trong ZIP.
