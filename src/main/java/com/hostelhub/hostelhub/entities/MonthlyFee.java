package com.hostelhub.hostelhub.entities;

import com.hostelhub.hostelhub.enums.PaymentMode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Getter
@Setter
public class MonthlyFee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    private Integer month;      // 1-12
    private Integer year;       // e.g. 2025

    private Double amount;

    @Enumerated(EnumType.STRING)
    private PaymentMode paymentMode;    // CASH or SCREENSHOT

    private String paymentScreenshot;   // file name if screenshot

    private LocalDate paidDate;

    private Boolean isPaid = false;

    public MonthlyFee() {
    }
}