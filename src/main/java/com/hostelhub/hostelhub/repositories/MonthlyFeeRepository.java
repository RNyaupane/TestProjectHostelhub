package com.hostelhub.hostelhub.repositories;

import com.hostelhub.hostelhub.entities.MonthlyFee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MonthlyFeeRepository extends JpaRepository<MonthlyFee, Long> {
    List<MonthlyFee> findByStudentId(Long studentId);

    List<MonthlyFee> findByStudentIdAndYear(Long studentId, Integer year);

    boolean existsByStudentIdAndMonthAndYear(Long studentId, Integer month, Integer year);
}