package com.hostelhub.hostelhub.entities;

import com.hostelhub.hostelhub.enums.Gender;
import com.hostelhub.hostelhub.enums.PaymentMode;
import com.hostelhub.hostelhub.enums.StudentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Getter
@Setter
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Basic Info ──────────────────────────────────────
    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email")
    @Column(unique = true)
    private String email;

    @NotBlank(message = "Phone is required")
    private String phone;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    // ── College Info ────────────────────────────────────
    private String collegeName;
    private String course;
    private String year;        // e.g. "1st", "2nd"

    // ── Parent/Guardian Info ────────────────────────────
    private String parentName;
    private String parentPhone;
    private String parentRelation;  // e.g. "Father", "Mother"

    // ── ID Proof ────────────────────────────────────────
    private String idProofImage;    // stores file name/path

    // ── Admission Fee ───────────────────────────────────
    private Double admissionFee = 2000.0;

    @Enumerated(EnumType.STRING)
    private PaymentMode admissionPaymentMode;   // CASH or SCREENSHOT

    private String admissionScreenshot;         // file name if screenshot

    private LocalDate admissionDate;

    // ── Room Assignment ─────────────────────────────────
    @ManyToOne
    @JoinColumn(name = "room_id")
    private Room room;

    // ── Status ──────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    private StudentStatus status = StudentStatus.ACTIVE;

    private LocalDate leaveDate;    // filled when student leaves

    public Student() {
    }
}