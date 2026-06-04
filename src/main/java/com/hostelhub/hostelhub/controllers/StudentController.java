package com.hostelhub.hostelhub.controllers;

import com.hostelhub.hostelhub.entities.Student;
import com.hostelhub.hostelhub.enums.Gender;
import com.hostelhub.hostelhub.enums.PaymentMode;
import com.hostelhub.hostelhub.enums.RoomStatus;
import com.hostelhub.hostelhub.repositories.RoomRepository;
import com.hostelhub.hostelhub.services.MonthlyFeeService;
import com.hostelhub.hostelhub.services.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private MonthlyFeeService monthlyFeeService;

    @Autowired
    private RoomRepository roomRepository;

    // ────────────────────────────────────────────────────
    // STUDENT LIST
    // GET /admin/students
    // ────────────────────────────────────────────────────
    @GetMapping("/students")
    public String studentList(Model model) {
        model.addAttribute("students", studentService.getAllStudents());
        model.addAttribute("content", "components/admin/student-list");
        return "layout/admin-layout";
    }

    // ────────────────────────────────────────────────────
    // REGISTER FORM
    // GET /admin/students/register
    // ────────────────────────────────────────────────────
    @GetMapping("/students/register")
    public String registerForm(Model model) {
        // Only show rooms that are not fully occupied
        model.addAttribute("availableRooms",
                roomRepository.findByStatusNot(RoomStatus.OCCUPIED));
        model.addAttribute("genders", Gender.values());
        model.addAttribute("content", "components/admin/student-register");
        return "layout/admin-layout";
    }

    // ────────────────────────────────────────────────────
    // SAVE STUDENT
    // POST /admin/students/save
    // ────────────────────────────────────────────────────
    @PostMapping("/students/save")
    public String saveStudent(
            @RequestParam("fullName") String fullName,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam("gender") Gender gender,
            @RequestParam(value = "collegeName", required = false) String collegeName,
            @RequestParam(value = "course", required = false) String course,
            @RequestParam(value = "year", required = false) String year,
            @RequestParam(value = "parentName", required = false) String parentName,
            @RequestParam(value = "parentPhone", required = false) String parentPhone,
            @RequestParam(value = "parentRelation", required = false) String parentRelation,
            @RequestParam("admissionPaymentMode") PaymentMode admissionPaymentMode,
            @RequestParam("roomId") Long roomId,
            @RequestParam(value = "idProof", required = false) MultipartFile idProof,
            @RequestParam(value = "admissionScreenshot", required = false) MultipartFile admissionScreenshot,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Student student = new Student();
            student.setFullName(fullName);
            student.setEmail(email);
            student.setPhone(phone);
            student.setGender(gender);
            student.setCollegeName(collegeName);
            student.setCourse(course);
            student.setYear(year);
            student.setParentName(parentName);
            student.setParentPhone(parentPhone);
            student.setParentRelation(parentRelation);
            student.setAdmissionPaymentMode(admissionPaymentMode);

            studentService.registerStudent(student, roomId, idProof, admissionScreenshot);
            redirectAttributes.addFlashAttribute("success", "Student registered successfully!");
            return "redirect:/admin/students";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/students/register";
        }
    }

    // ────────────────────────────────────────────────────
    // STUDENT DETAIL
    // GET /admin/students/{id}
    // ────────────────────────────────────────────────────
    @GetMapping("/students/{id}")
    public String studentDetail(@PathVariable Long id, Model model) {
        model.addAttribute("student", studentService.getStudentById(id));
        model.addAttribute("fees", monthlyFeeService.getFeesByStudent(id));
        model.addAttribute("content", "components/admin/student-detail");
        return "layout/admin-layout";
    }

    // ────────────────────────────────────────────────────
    // MARK AS LEFT
    // GET /admin/students/{id}/leave
    // ────────────────────────────────────────────────────
    @GetMapping("/students/{id}/leave")
    public String markAsLeft(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            studentService.markStudentAsLeft(id);
            redirectAttributes.addFlashAttribute("success", "Student marked as left.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/students";
    }

    // ────────────────────────────────────────────────────
    // FEE PAYMENT FORM
    // GET /admin/fees/pay/{studentId}
    // ────────────────────────────────────────────────────
    @GetMapping("/fees/pay/{studentId}")
    public String feePayForm(@PathVariable Long studentId, Model model) {
        model.addAttribute("student", studentService.getStudentById(studentId));
        model.addAttribute("content", "components/admin/fee-pay");
        return "layout/admin-layout";
    }

    // ────────────────────────────────────────────────────
    // SAVE FEE
    // POST /admin/fees/save
    // ────────────────────────────────────────────────────
    @PostMapping("/fees/save")
    public String saveFee(
            @RequestParam("studentId") Long studentId,
            @RequestParam("month") Integer month,
            @RequestParam("year") Integer year,
            @RequestParam("amount") Double amount,
            @RequestParam("paymentMode") PaymentMode paymentMode,
            @RequestParam(value = "screenshot", required = false) MultipartFile screenshot,
            RedirectAttributes redirectAttributes
    ) {
        try {
            monthlyFeeService.payMonthlyFee(studentId, month, year, amount, paymentMode, screenshot);
            redirectAttributes.addFlashAttribute("success", "Fee recorded successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/students/" + studentId;
    }
}