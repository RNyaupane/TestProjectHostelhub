package com.hostelhub.hostelhub.controllers;

import com.hostelhub.hostelhub.entities.MonthlyFee;
import com.hostelhub.hostelhub.enums.PaymentMode;
import com.hostelhub.hostelhub.services.MonthlyFeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/fees")
@CrossOrigin(origins = "*")
public class MonthlyFeeController {

    @Autowired
    private MonthlyFeeService monthlyFeeService;

    // ────────────────────────────────────────────────────
    // PAY MONTHLY FEE
    // POST /api/fees/pay
    // ────────────────────────────────────────────────────
    @PostMapping("/pay")
    public ResponseEntity<?> payFee(
            @RequestParam("studentId") Long studentId,
            @RequestParam("month") Integer month,
            @RequestParam("year") Integer year,
            @RequestParam("amount") Double amount,
            @RequestParam("paymentMode") PaymentMode paymentMode,
            @RequestParam(value = "screenshot", required = false) MultipartFile screenshot
    ) {
        try {
            MonthlyFee fee = monthlyFeeService.payMonthlyFee(
                    studentId, month, year, amount, paymentMode, screenshot
            );
            return ResponseEntity.ok(fee);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ────────────────────────────────────────────────────
    // GET ALL FEES OF A STUDENT
    // GET /api/fees/student/{studentId}
    // ────────────────────────────────────────────────────
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<MonthlyFee>> getFeesByStudent(
            @PathVariable Long studentId
    ) {
        return ResponseEntity.ok(monthlyFeeService.getFeesByStudent(studentId));
    }

    // ────────────────────────────────────────────────────
    // GET FEES BY STUDENT AND YEAR
    // GET /api/fees/student/{studentId}/year/{year}
    // ────────────────────────────────────────────────────
    @GetMapping("/student/{studentId}/year/{year}")
    public ResponseEntity<List<MonthlyFee>> getFeesByStudentAndYear(
            @PathVariable Long studentId,
            @PathVariable Integer year
    ) {
        return ResponseEntity.ok(monthlyFeeService.getFeesByStudentAndYear(studentId, year));
    }

    // ────────────────────────────────────────────────────
    // GET ALL FEES (admin view)
    // GET /api/fees
    // ────────────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<MonthlyFee>> getAllFees() {
        return ResponseEntity.ok(monthlyFeeService.getAllFees());
    }
}