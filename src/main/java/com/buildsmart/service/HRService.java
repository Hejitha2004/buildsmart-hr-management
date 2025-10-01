package com.buildsmart.service;

import com.buildsmart.entity.*;
import com.buildsmart.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class HRService {
    
    @Autowired
    private WorkerRepository workerRepository;
    
    @Autowired
    private AttendanceRepository attendanceRepository;
    
    @Autowired
    private LeaveRequestRepository leaveRequestRepository;
    
    @Autowired
    private PayrollRepository payrollRepository;
    
    // ==================== WORKER MANAGEMENT ====================
    
    public Worker createWorker(Worker worker) {
        // Check if employee ID already exists
        if (workerRepository.findByEmployeeId(worker.getEmployeeId()).isPresent()) {
            throw new RuntimeException("Employee ID already exists");
        }
        return workerRepository.save(worker);
    }
    
    public Worker updateWorker(Long id, Worker updatedWorker) {
        Worker worker = workerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Worker not found"));
        
        worker.setFullName(updatedWorker.getFullName());
        worker.setEmail(updatedWorker.getEmail());
        worker.setPhone(updatedWorker.getPhone());
        worker.setDesignation(updatedWorker.getDesignation());
        worker.setAddress(updatedWorker.getAddress());
        worker.setMonthlySalary(updatedWorker.getMonthlySalary());
        worker.setStatus(updatedWorker.getStatus());
        
        return workerRepository.save(worker);
    }
    
    public void deleteWorker(Long id) {
        Worker worker = workerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Worker not found"));
        worker.setIsActive(false);
        workerRepository.save(worker);
    }
    
    public Worker getWorkerById(Long id) {
        return workerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Worker not found"));
    }
    
    public List<Worker> getAllActiveWorkers() {
        return workerRepository.findByIsActiveTrue();
    }
    
    public List<Worker> searchWorkers(String keyword) {
        return workerRepository.searchWorkers(keyword);
    }
    
    // ==================== ATTENDANCE MANAGEMENT ====================
    
    public Attendance markAttendance(Long workerId, LocalDate date, LocalTime checkInTime, String status) {
        Worker worker = getWorkerById(workerId);
        
        // Check if attendance already marked
        Optional<Attendance> existing = attendanceRepository.findByWorkerAndDate(worker, date);
        if (existing.isPresent()) {
            throw new RuntimeException("Attendance already marked for this date");
        }
        
        Attendance attendance = new Attendance(worker, date, checkInTime, status);
        return attendanceRepository.save(attendance);
    }
    
    public Attendance updateCheckout(Long attendanceId, LocalTime checkOutTime) {
        Attendance attendance = attendanceRepository.findById(attendanceId)
            .orElseThrow(() -> new RuntimeException("Attendance record not found"));
        
        attendance.setCheckOutTime(checkOutTime);
        return attendanceRepository.save(attendance);
    }
    
    public List<Attendance> getWorkerAttendance(Long workerId, LocalDate startDate, LocalDate endDate) {
        Worker worker = getWorkerById(workerId);
        return attendanceRepository.findByWorkerAndDateBetween(worker, startDate, endDate);
    }
    
    public List<Attendance> getTodayAttendance() {
        return attendanceRepository.findByDate(LocalDate.now());
    }
    
    public void markAbsentWorkers(LocalDate date) {
        List<Worker> allWorkers = getAllActiveWorkers();
        
        for (Worker worker : allWorkers) {
            Optional<Attendance> attendance = attendanceRepository.findByWorkerAndDate(worker, date);
            
            if (attendance.isEmpty()) {
                Attendance absentRecord = new Attendance(worker, date, null, "Absent");
                attendanceRepository.save(absentRecord);
            }
        }
    }
    
    // ==================== LEAVE REQUEST MANAGEMENT ====================
    
    public LeaveRequest submitLeaveRequest(LeaveRequest leaveRequest) {
        return leaveRequestRepository.save(leaveRequest);
    }
    
    public LeaveRequest approveLeaveRequest(Long requestId, String hrName, String remarks) {
        LeaveRequest request = leaveRequestRepository.findById(requestId)
            .orElseThrow(() -> new RuntimeException("Leave request not found"));
        
        request.setStatus("Approved");
        request.setReviewedBy(hrName);
        request.setReviewedAt(LocalDate.now());
        request.setHrRemarks(remarks);
        
        // Update worker status if leave is current or upcoming
        Worker worker = request.getWorker();
        LocalDate today = LocalDate.now();
        if ((request.getStartDate().isEqual(today) || request.getStartDate().isAfter(today)) 
            && request.getEndDate().isAfter(today)) {
            worker.setStatus("On Leave");
            workerRepository.save(worker);
        }
        
        return leaveRequestRepository.save(request);
    }
    
    public LeaveRequest rejectLeaveRequest(Long requestId, String hrName, String remarks) {
        LeaveRequest request = leaveRequestRepository.findById(requestId)
            .orElseThrow(() -> new RuntimeException("Leave request not found"));
        
        request.setStatus("Rejected");
        request.setReviewedBy(hrName);
        request.setReviewedAt(LocalDate.now());
        request.setHrRemarks(remarks);
        
        return leaveRequestRepository.save(request);
    }
    
    public List<LeaveRequest> getPendingLeaveRequests() {
        return leaveRequestRepository.findPendingRequests();
    }
    
    public List<LeaveRequest> getWorkerLeaveHistory(Long workerId) {
        Worker worker = getWorkerById(workerId);
        return leaveRequestRepository.findByWorker(worker);
    }
    
    // ==================== PAYROLL MANAGEMENT ====================
    
    public Payroll generatePayroll(Long workerId, Integer month, Integer year, String hrName) {
        Worker worker = getWorkerById(workerId);
        
        // Check if payroll already exists
        Optional<Payroll> existing = payrollRepository.findByWorkerAndMonthAndYear(worker, month, year);
        if (existing.isPresent()) {
            throw new RuntimeException("Payroll already generated for this period");
        }
        
        // Calculate date range for the month
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        
        // Get attendance data
        List<Attendance> attendanceList = attendanceRepository.findByWorkerAndDateBetween(worker, startDate, endDate);
        
        int workingDays = yearMonth.lengthOfMonth();
        int presentDays = (int) attendanceList.stream()
            .filter(a -> "Present".equals(a.getStatus()) || "Late".equals(a.getStatus()))
            .count();
        
        // Count approved leaves for this month
        long approvedLeaves = leaveRequestRepository.countApprovedLeavesByWorkerAndDateRange(worker, startDate, endDate);
        int leaveDays = (int) approvedLeaves;
        
        // Present days should include approved leaves
        presentDays += leaveDays;
        
        int absentDays = workingDays - presentDays;
        
        // Create payroll
        Payroll payroll = new Payroll(worker, month, year, worker.getMonthlySalary(), 
                                     workingDays, presentDays, leaveDays, absentDays);
        payroll.setProcessedBy(hrName);
        payroll.setProcessedAt(LocalDate.now());
        payroll.setStatus("Processed");
        
        return payrollRepository.save(payroll);
    }
    
    public Payroll updatePayroll(Long payrollId, Double allowances, Double deductions, Double overtimePay) {
        Payroll payroll = payrollRepository.findById(payrollId)
            .orElseThrow(() -> new RuntimeException("Payroll not found"));
        
        payroll.setAllowances(allowances);
        payroll.setDeductions(deductions);
        payroll.setOvertimePay(overtimePay);
        
        return payrollRepository.save(payroll);
    }
    
    public Payroll markPayrollAsPaid(Long payrollId) {
        Payroll payroll = payrollRepository.findById(payrollId)
            .orElseThrow(() -> new RuntimeException("Payroll not found"));
        
        payroll.setStatus("Paid");
        payroll.setPaymentDate(LocalDate.now());
        
        return payrollRepository.save(payroll);
    }
    
    public List<Payroll> getMonthlyPayroll(Integer month, Integer year) {
        return payrollRepository.findPayrollForMonth(month, year);
    }
    
    public Payroll getWorkerPayroll(Long workerId, Integer month, Integer year) {
        Worker worker = getWorkerById(workerId);
        return payrollRepository.findByWorkerAndMonthAndYear(worker, month, year)
            .orElseThrow(() -> new RuntimeException("Payroll not found for this period"));
    }
    
    // ==================== DASHBOARD & STATISTICS ====================
    
    public long getTotalActiveWorkers() {
        return workerRepository.countByIsActiveTrue();
    }
    
    public long getTodayPresentCount() {
        return attendanceRepository.findByDate(LocalDate.now()).stream()
            .filter(a -> "Present".equals(a.getStatus()))
            .count();
    }
    
    public long getPendingLeaveCount() {
        return leaveRequestRepository.findPendingRequests().size();
    }
    
    public Double getMonthlyPayrollTotal(Integer month, Integer year) {
        Double total = payrollRepository.getTotalPayrollForMonth(month, year);
        return total != null ? total : 0.0;
    }
}