package btvn.it213_ss6_ex1;

import btvn.it213_ss6_ex1.dto.TransferRequest;
import btvn.it213_ss6_ex1.dto.TransferResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.math.BigDecimal;
import java.util.Set;

/**
 * Lớp Demo giả lập gửi yêu cầu chuyển khoản và chứng minh cơ chế Validation chặn đứng request lỗi.
 */
public class TransferRequestDemo {

    public static void main(String[] args) {
        System.out.println("==========================================================================");
        System.out.println("   RIKKEIPAY ASSISTANT SUITE - BÀI 1: VALIDATION DEMO GIAO DỊCH CHUYỂN KHOẢN   ");
        System.out.println("==========================================================================");

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        // 1. Giả lập trường hợp 1: Request hợp lệ
        System.out.println("\n>>> SCENARIO 1: Gửi yêu cầu chuyển khoản HỢP LỆ");
        TransferRequest validReq = new TransferRequest(
                "USER_ACCOUNT_999",
                "0123456789",
                "VCB",
                new BigDecimal("500000"),
                "Chuyen tien mung sinh nhat"
        );

        Set<ConstraintViolation<TransferRequest>> validViolations = validator.validate(validReq);
        if (validViolations.isEmpty()) {
            System.out.println("[SUCCESS] Request hợp lệ! Dữ liệu đã sẵn sàng chuyển tới Core Banking.");
            TransferResponse response = TransferResponse.success("TXN-20260819-001", "Giao dịch chuyển khoản thành công");
            System.out.println("Core Banking Response: " + response);
        } else {
            System.out.println("[ERROR] Lỗi không mong muốn trên request hợp lệ!");
        }

        // 2. Giả lập trường hợp 2: Request KHÔNG HỢP LỆ (vi phạm các ràng buộc)
        System.out.println("\n>>> SCENARIO 2: Gửi yêu cầu chuyển khoản KHÔNG HỢP LỆ (Giả lập dữ liệu lỗi)");
        TransferRequest invalidReq = new TransferRequest(
                "",                             // senderAccountId bị rỗng
                "123",                          // receiverAccountNumber < 6 chữ số
                "UNKNOWN_BANK",                 // bankCode không hợp lệ
                new BigDecimal("5000"),         // amount <= 10,000 VND
                ""                              // description bị rỗng
        );

        System.out.println("Dữ liệu đầu vào không hợp lệ: " + invalidReq);
        Set<ConstraintViolation<TransferRequest>> invalidViolations = validator.validate(invalidReq);

        if (!invalidViolations.isEmpty()) {
            System.out.println("\n[BLOCKED] CƠ CHẾ VALIDATION ĐÃ CHẶN ĐỨNG REQUEST LỖI!");
            System.out.println("Chi tiết các quy tắc vi phạm (" + invalidViolations.size() + " lỗi):");
            int count = 1;
            for (ConstraintViolation<TransferRequest> violation : invalidViolations) {
                System.out.printf("   %d. Trường '%s': %s (Giá trị vi phạm: '%s')%n",
                        count++,
                        violation.getPropertyPath(),
                        violation.getMessage(),
                        violation.getInvalidValue());
            }
            TransferResponse errorResponse = TransferResponse.failed("N/A", "Yêu cầu giao dịch không hợp lệ. Đã bị Validation chặn đứng.");
            System.out.println("Core Banking Response: " + errorResponse);
        }

        System.out.println("\n==========================================================================");
    }
}
