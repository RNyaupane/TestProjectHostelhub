package com.hostelhub.hostelhub.services;

import com.hostelhub.hostelhub.entities.MonthlyFee;
import com.hostelhub.hostelhub.entities.Student;
import com.hostelhub.hostelhub.enums.PaymentMode;
import com.hostelhub.hostelhub.repositories.MonthlyFeeRepository;
import com.hostelhub.hostelhub.repositories.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Service
public class MonthlyFeeService {

    @Autowired
    private MonthlyFeeRepository monthlyFeeRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private StudentService studentService; // reuse file upload helper

    // ────────────────────────────────────────────────────
    // PAY MONTHLY FEE
    // ────────────────────────────────────────────────────
    public MonthlyFee payMonthlyFee(Long studentId,
                                    Integer month,
                                    Integer year,
                                    Double amount,
                                    PaymentMode paymentMode,
                                    MultipartFile screenshot) throws IOException {

        // 1. Check student exists
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + studentId));

        // 2. Check if fee already paid for this month
        boolean alreadyPaid = monthlyFeeRepository
                .existsByStudentIdAndMonthAndYear(studentId, month, year);
        if (alreadyPaid) {
            throw new RuntimeException("Fee already paid for month " + month + "/" + year);
        }

        // 3. Build fee record
        MonthlyFee fee = new MonthlyFee();
        fee.setStudent(student);
        fee.setMonth(month);
        fee.setYear(year);
        fee.setAmount(amount);
        fee.setPaymentMode(paymentMode);
        fee.setPaidDate(LocalDate.now());
        fee.setIsPaid(true);

        // 4. Upload screenshot if provided
        if (screenshot != null && !screenshot.isEmpty()) {
            fee.setPaymentScreenshot(studentService.saveFile(screenshot));
        }

        return monthlyFeeRepository.save(fee);
    }

    // ────────────────────────────────────────────────────
    // GET ALL FEES OF A STUDENT
    // ────────────────────────────────────────────────────
    public List<MonthlyFee> getFeesByStudent(Long studentId) {
        return monthlyFeeRepository.findByStudentId(studentId);
    }

    // ────────────────────────────────────────────────────
    // GET FEES BY STUDENT AND YEAR
    // ────────────────────────────────────────────────────
    public List<MonthlyFee> getFeesByStudentAndYear(Long studentId, Integer year) {
        return monthlyFeeRepository.findByStudentIdAndYear(studentId, year);
    }

    // ────────────────────────────────────────────────────
    // GET ALL FEES (admin view)
    // ────────────────────────────────────────────────────
    public List<MonthlyFee> getAllFees() {
        return monthlyFeeRepository.findAll();
    }
}