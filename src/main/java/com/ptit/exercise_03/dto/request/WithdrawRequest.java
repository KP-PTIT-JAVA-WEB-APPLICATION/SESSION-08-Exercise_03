package com.ptit.exercise_03.dto.request;

import com.ptit.exercise_03.validation.MultipleOfTenThousand;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class WithdrawRequest {
    @NotNull(message = "Số tiền không được để trống")
    @Min(value = 50000, message = "Số tiền tối thiểu là 50.000 VNĐ")
    @MultipleOfTenThousand(message = "Số tiền rút không hợp lệ, ATM chỉ hỗ trợ bội số 10.000 VNĐ")

    private Long withdrawAmount;
    private String bankCode;
    private String accountNumber;

    public Long getWithdrawAmount() {
        return withdrawAmount;
    }

    public void setWithdrawAmount(Long withdrawAmount) {
        this.withdrawAmount = withdrawAmount;
    }

    public String getBankCode() {
        return bankCode;
    }

    public void setBankCode(String bankCode) {
        this.bankCode = bankCode;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
}