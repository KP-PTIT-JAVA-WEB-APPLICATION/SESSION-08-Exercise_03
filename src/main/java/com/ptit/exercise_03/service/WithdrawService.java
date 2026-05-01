package com.ptit.exercise_03.service;
import com.ptit.exercise_03.dto.request.WithdrawRequest;
import org.springframework.stereotype.Service;

@Service
public class WithdrawService {

    public void processWithdrawal(WithdrawRequest request) {
        System.out.println("Đang xử lý rút tiền: " + request.getWithdrawAmount());
    }
}