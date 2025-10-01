package com.buildsmart.repository;

import com.buildsmart.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
//import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
@Repository
public interface PayrollRepository extends JpaRepository<Payroll, Long> {
    
    Optional<Payroll> findByWorkerAndMonthAndYear(Worker worker, Integer month, Integer year);
    
    List<Payroll> findByWorker(Worker worker);
    
    List<Payroll> findByMonthAndYear(Integer month, Integer year);
    
    List<Payroll> findByStatus(String status);
    
    List<Payroll> findByYear(Integer year);
    
    @Query("SELECT p FROM Payroll p WHERE p.month = :month AND p.year = :year ORDER BY p.worker.employeeId")
    List<Payroll> findPayrollForMonth(@Param("month") Integer month, @Param("year") Integer year);
    
    @Query("SELECT SUM(p.netSalary) FROM Payroll p WHERE p.month = :month AND p.year = :year AND p.status = 'Paid'")
    Double getTotalPayrollForMonth(@Param("month") Integer month, @Param("year") Integer year);
}