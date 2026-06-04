package com.hostelhub.hostelhub.repositories;

import com.hostelhub.hostelhub.entities.Student;
import com.hostelhub.hostelhub.enums.StudentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByRoomId(Long roomId);

    List<Student> findByStatus(StudentStatus status);

    long countByRoomIdAndStatus(Long roomId, StudentStatus status);
}