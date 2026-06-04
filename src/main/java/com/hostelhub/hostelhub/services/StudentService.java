package com.hostelhub.hostelhub.services;

import com.hostelhub.hostelhub.entities.Room;
import com.hostelhub.hostelhub.entities.Student;
import com.hostelhub.hostelhub.enums.RoomStatus;
import com.hostelhub.hostelhub.enums.StudentStatus;
import com.hostelhub.hostelhub.repositories.RoomRepository;
import com.hostelhub.hostelhub.repositories.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.List;

@Service
public class StudentService {

    // ── Upload folder (change path if needed) ───────────
    private final String UPLOAD_DIR = "uploads/";
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private RoomRepository roomRepository;

    // ────────────────────────────────────────────────────
    // FILE UPLOAD HELPER
    // ────────────────────────────────────────────────────
    public String saveFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return null;

        // Create uploads folder if not exists
        Files.createDirectories(Paths.get(UPLOAD_DIR));

        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(UPLOAD_DIR + fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        return fileName;
    }

    // ────────────────────────────────────────────────────
    // ROOM STATUS AUTO-UPDATE
    // ────────────────────────────────────────────────────
    private void updateRoomStatus(Room room) {
        // Count only ACTIVE students in this room
        long activeStudents = studentRepository.countByRoomIdAndStatus(room.getId(), StudentStatus.ACTIVE);

        if (activeStudents == 0) {
            room.setStatus(RoomStatus.AVAILABLE);
        } else if (activeStudents >= room.getCapacity()) {
            room.setStatus(RoomStatus.OCCUPIED);
        } else {
            room.setStatus(RoomStatus.PARTIALLY_AVAILABLE);
        }

        roomRepository.save(room);
    }

    // ────────────────────────────────────────────────────
    // REGISTER STUDENT
    // ────────────────────────────────────────────────────
    public Student registerStudent(Student student,
                                   Long roomId,
                                   MultipartFile idProof,
                                   MultipartFile admissionScreenshot) throws IOException {

        // 1. Find room
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found with id: " + roomId));

        // 2. Check room is not already full
        long activeStudents = studentRepository.countByRoomIdAndStatus(roomId, StudentStatus.ACTIVE);
        if (activeStudents >= room.getCapacity()) {
            throw new RuntimeException("Room " + room.getRoomNumber() + " is already full!");
        }

        // 3. Upload ID proof
        if (idProof != null && !idProof.isEmpty()) {
            student.setIdProofImage(saveFile(idProof));
        }

        // 4. Upload admission screenshot (if payment mode is SCREENSHOT)
        if (admissionScreenshot != null && !admissionScreenshot.isEmpty()) {
            student.setAdmissionScreenshot(saveFile(admissionScreenshot));
        }

        // 5. Set room and defaults
        student.setRoom(room);
        student.setAdmissionDate(LocalDate.now());
        student.setStatus(StudentStatus.ACTIVE);
        student.setAdmissionFee(2000.0);

        // 6. Save student
        Student saved = studentRepository.save(student);

        // 7. Auto-update room status
        updateRoomStatus(room);

        return saved;
    }

    // ────────────────────────────────────────────────────
    // MARK STUDENT AS LEFT
    // ────────────────────────────────────────────────────
    public Student markStudentAsLeft(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + studentId));

        student.setStatus(StudentStatus.LEFT);
        student.setLeaveDate(LocalDate.now());
        studentRepository.save(student);

        // Auto-update room status
        if (student.getRoom() != null) {
            updateRoomStatus(student.getRoom());
        }

        return student;
    }

    // ────────────────────────────────────────────────────
    // GET ALL STUDENTS
    // ────────────────────────────────────────────────────
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // ────────────────────────────────────────────────────
    // GET ACTIVE STUDENTS ONLY
    // ────────────────────────────────────────────────────
    public List<Student> getActiveStudents() {
        return studentRepository.findByStatus(StudentStatus.ACTIVE);
    }

    // ────────────────────────────────────────────────────
    // GET STUDENT BY ID
    // ────────────────────────────────────────────────────
    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + id));
    }

    // ────────────────────────────────────────────────────
    // GET STUDENTS BY ROOM
    // ────────────────────────────────────────────────────
    public List<Student> getStudentsByRoom(Long roomId) {
        return studentRepository.findByRoomId(roomId);
    }

    // ────────────────────────────────────────────────────
    // UPDATE STUDENT INFO
    // ────────────────────────────────────────────────────
    public Student updateStudent(Long id, Student updatedData) {
        Student existing = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + id));

        existing.setFullName(updatedData.getFullName());
        existing.setEmail(updatedData.getEmail());
        existing.setPhone(updatedData.getPhone());
        existing.setGender(updatedData.getGender());
        existing.setCollegeName(updatedData.getCollegeName());
        existing.setCourse(updatedData.getCourse());
        existing.setYear(updatedData.getYear());
        existing.setParentName(updatedData.getParentName());
        existing.setParentPhone(updatedData.getParentPhone());
        existing.setParentRelation(updatedData.getParentRelation());

        return studentRepository.save(existing);
    }
}