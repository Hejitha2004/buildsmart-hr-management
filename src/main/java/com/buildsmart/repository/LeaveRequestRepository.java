package com.buildsmart.repository;

import com.buildsmart.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
//import java.util.Optional;
@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    
    List<LeaveRequest> findByWorker(Worker worker);
    
    List<LeaveRequest> findByStatus(String status);
    
    List<LeaveRequest> findByWorkerAndStatus(Worker worker, String status);
    
    List<LeaveRequest> findByStartDateBetween(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.status = 'Pending' ORDER BY lr.submittedAt ASC")
    List<LeaveRequest> findPendingRequests();
    
    @Query("SELECT COUNT(lr) FROM LeaveRequest lr WHERE lr.worker = :worker AND lr.status = 'Approved' AND lr.startDate BETWEEN :startDate AND :endDate")
    long countApprovedLeavesByWorkerAndDateRange(@Param("worker") Worker worker, 
                                                   @Param("startDate") LocalDate startDate, 
                                                   @Param("endDate") LocalDate endDate);
    
    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.startDate <= :endDate AND lr.endDate >= :startDate AND lr.status = 'Approved'")
    List<LeaveRequest> findOverlappingApprovedLeaves(@Param("startDate") LocalDate startDate, 
                                                      @Param("endDate") LocalDate endDate);
}