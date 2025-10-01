package com.buildsmart.repository;

import com.buildsmart.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
//import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// Worker Repository
@Repository
public interface WorkerRepository extends JpaRepository<Worker, Long> {
    
    Optional<Worker> findByEmployeeId(String employeeId);
    
    Optional<Worker> findByEmail(String email);
    
    List<Worker> findByIsActiveTrue();
    
    List<Worker> findByStatus(String status);
    
    List<Worker> findByDesignation(String designation);
    
    @Query("SELECT w FROM Worker w WHERE w.fullName LIKE %:keyword% OR w.employeeId LIKE %:keyword%")
    List<Worker> searchWorkers(@Param("keyword") String keyword);
    
    long countByIsActiveTrue();
}