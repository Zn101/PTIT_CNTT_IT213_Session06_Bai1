package btvn.it213_ss6_ex1.dto;

import btvn.it213_ss6_ex1.enums.TransactionStatus;

/**
 * Record đại diện cho kết quả giao dịch chuyển khoản từ Core Banking.
 */
public record TransferResponse(
        String transactionId,
        TransactionStatus status,
        String message
) {
    public static TransferResponse success(String transactionId, String message) {
        return new TransferResponse(transactionId, TransactionStatus.SUCCESS, message);
    }

    public static TransferResponse failed(String transactionId, String message) {
        return new TransferResponse(transactionId, TransactionStatus.FAILED, message);
    }
}
