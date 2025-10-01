package com.buildsmart.repository;

import com.buildsmart.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;


import java.util.List;
import java.util.Optional;
@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    
    Optional<Attendance> findByWorkerAndDate(Worker worker, LocalDate date);
    
    List<Attendance> findByWorker(Worker worker);
    
    List<Attendance> findByDate(LocalDate date);
    
    List<Attendance> findByWorkerAndDateBetween(Worker worker,LocalDate startDate, LocalDate endDate);
    
    List<Attendance> findByDateBetween(LocalDate startDate, LocalDate endDate);
    
    List<Attendance> findByStatus(String status);
    
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.worker = :worker AND a.date BETWEEN :startDate AND :endDate AND a.status = :status")
    long countByWorkerAndDateRangeAndStatus(@Param("worker") Worker worker, 
                                             @Param("startDate") LocalDate startDate, 
                                             @Param("endDate") LocalDate endDate, 
                                             @Param("status") String status);
    
    @Query("SELECT a FROM Attendance a WHERE a.date = :date AND a.status = 'Absent'")
    List<Attendance> findAbsentWorkersForDate(@Param("date") LocalDate date);
}