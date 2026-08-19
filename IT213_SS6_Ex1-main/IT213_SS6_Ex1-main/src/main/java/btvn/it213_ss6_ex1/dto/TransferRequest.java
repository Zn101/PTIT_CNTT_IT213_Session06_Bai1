package btvn.it213_ss6_ex1.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Record đại diện cho yêu cầu chuyển khoản ngân hàng trong hệ thống RikkeiPay.
 * Chứa các thông tin cần thiết và các ràng buộc dữ liệu (Validation).
 */
public record TransferRequest(
        @NotBlank(message = "ID tài khoản nguồn (senderAccountId) không được để trống")
        String senderAccountId,

        @NotBlank(message = "Số tài khoản nhận (receiverAccountNumber) không được để trống")
        @Pattern(regexp = "^[0-9]{6,20}$", message = "Số tài khoản nhận phải từ 6 đến 20 chữ số hợp lệ")
        String receiverAccountNumber,

        @NotBlank(message = "Mã ngân hàng nhận (bankCode) không được để trống")
        @Pattern(
                regexp = "^(VCB|TCB|MB|ACB|BIDV|CTG|VPB|TPB|AGRIBANK|SACOMBANK)$",
                message = "Mã ngân hàng nhận phải nằm trong danh sách hợp lệ (VCB, TCB, MB, ACB, BIDV, CTG, VPB, TPB, AGRIBANK, SACOMBANK)"
        )
        String bankCode,

        @NotNull(message = "Số tiền chuyển khoản (amount) không được để trống")
        @DecimalMin(value = "10000", inclusive = false, message = "Số tiền chuyển khoản phải lớn hơn 10,000 VND")
        BigDecimal amount,

        @NotBlank(message = "Nội dung chuyển khoản (description) không được để trống")
        @Size(max = 255, message = "Nội dung chuyển khoản không được vượt quá 255 ký tự")
        String description
) {
}
