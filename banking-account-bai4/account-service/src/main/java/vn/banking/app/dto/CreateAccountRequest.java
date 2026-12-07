package vn.banking.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateAccountRequest(
        @NotBlank(message = "Số tài khoản không được để trống")
        @Pattern(regexp = "[0-9]{6,20}", message = "Số tài khoản phải gồm 6 đến 20 chữ số")
        String accountNumber,
        @NotBlank(message = "Tên chủ tài khoản không được để trống")
        @Size(max = 100, message = "Tên chủ tài khoản tối đa 100 ký tự")
        String ownerName
) {}
