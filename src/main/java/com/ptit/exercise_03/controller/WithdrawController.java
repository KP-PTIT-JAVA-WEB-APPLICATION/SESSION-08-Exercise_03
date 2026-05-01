package com.ptit.exercise_03.controller;

import com.ptit.exercise_03.dto.request.WithdrawRequest;
import com.ptit.exercise_03.service.WithdrawService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/wallet")
public class WithdrawController {
    private final WithdrawService withdrawService;

    public WithdrawController(WithdrawService withdrawService) {
        this.withdrawService = withdrawService;
    }

    @PostMapping("/withdraw")
    public ResponseEntity<String> withdraw(@Valid @RequestBody WithdrawRequest request) {
        withdrawService.processWithdrawal(request);
        return ResponseEntity.ok("Yêu cầu rút tiền đang được xử lý");
    }
}