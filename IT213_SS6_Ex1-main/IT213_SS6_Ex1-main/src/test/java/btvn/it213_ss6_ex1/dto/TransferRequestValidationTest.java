package btvn.it213_ss6_ex1.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransferRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Gửi TransferRequest hợp lệ - Phải vượt qua Validation thành công")
    void testValidTransferRequest() {
        TransferRequest validRequest = new TransferRequest(
                "ACC-1001",
                "19035678901234",
                "VCB",
                new BigDecimal("50000"),
                "Chuyen tien mua hang RikkeiPay"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(validRequest);
        System.out.println("========== [TEST] KIỂM TRA REQUEST HỢP LỆ ==========");
        System.out.println("Request: " + validRequest);
        System.out.println("Số lượng vi phạm (Violations count): " + violations.size());
        assertTrue(violations.isEmpty(), "Request hợp lệ không được có vi phạm validation nào!");
    }

    @Test
    @DisplayName("Gửi TransferRequest không hợp lệ - Validation phải chặn đứng và trả về lỗi chi tiết")
    void testInvalidTransferRequest() {
        // Request vi phạm nhiều điều kiện:
        // 1. senderAccountId bị rỗng ("")
        // 2. receiverAccountNumber bị rỗng ("")
        // 3. bankCode không nằm trong danh sách hợp lệ ("XYZ_BANK")
        // 4. amount = 5,000 VND (<= 10,000 VND)
        // 5. description bị rỗng ("")
        TransferRequest invalidRequest = new TransferRequest(
                "",
                "",
                "XYZ_BANK",
                new BigDecimal("5000"),
                ""
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(invalidRequest);

        System.out.println("\n========== [TEST] KIỂM TRA REQUEST KHÔNG HỢP LỆ (CHẶN ĐỨNG GIAO DỊCH) ==========");
        System.out.println("Request lỗi: " + invalidRequest);
        System.out.println("Số lỗi bị chặn đứng bởi Validator: " + violations.size());
        System.out.println("--- CHI TIẾT LỖI DỮ LIỆU BỊ CHẶN ---");

        for (ConstraintViolation<TransferRequest> violation : violations) {
            System.out.printf("  [LỖI] Trường '%s': %s (Giá trị truyền vào: '%s')%n",
                    violation.getPropertyPath(),
                    violation.getMessage(),
                    violation.getInvalidValue());
        }

        assertFalse(violations.isEmpty(), "Request không hợp lệ phải bị Validation chặn đứng!");
    }

    @Test
    @DisplayName("Gửi TransferRequest với số tiền chính xác 10,000 VND - Phải bị chặn (Yêu cầu > 10,000 VND)")
    void testBoundaryAmountTransferRequest() {
        TransferRequest boundaryRequest = new TransferRequest(
                "ACC-1001",
                "19035678901234",
                "TCB",
                new BigDecimal("10000"), // Bằng 10000 -> Vi phạm inclusive = false
                "Chuyen 10k VND"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(boundaryRequest);

        System.out.println("\n========== [TEST] KIỂM TRA RÀNG BUỘC SỐ TIỀN 10,000 VND ==========");
        System.out.println("Request: " + boundaryRequest);
        for (ConstraintViolation<TransferRequest> violation : violations) {
            System.out.printf("  [LỖI] Trường '%s': %s%n",
                    violation.getPropertyPath(),
                    violation.getMessage());
        }

        assertFalse(violations.isEmpty(), "Số tiền = 10,000 VND phải bị chặn (Phải lớn hơn 10,000 VND)!");
    }
}
