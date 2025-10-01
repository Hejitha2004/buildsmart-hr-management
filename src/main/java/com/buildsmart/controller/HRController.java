package com.buildsmart.controller;

import com.buildsmart.entity.*;
import com.buildsmart.service.HRService;
import com.buildsmart.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/hr")
@CrossOrigin(origins = "*")
public class HRController {
    
    @Autowired
    private HRService hrService;
    
    @Autowired
    private AttendanceRepository attendanceRepository;
    
    @Autowired
    private LeaveRequestRepository leaveRequestRepository;
    
    @Autowired
    private PayrollRepository payrollRepository;
    
    @Autowired
    private WorkerRepository workerRepository;
    
    // ==================== WORKER ENDPOINTS ====================
    
    @PostMapping("/workers")
    public ResponseEntity<?> createWorker(@RequestBody Worker worker) {
        try {
            Worker created = hrService.createWorker(worker);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PutMapping("/workers/{id}")
    public ResponseEntity<?> updateWorker(@PathVariable Long id, @RequestBody Worker worker) {
        try {
            Worker updated = hrService.updateWorker(id, worker);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/workers/{id}")
    public ResponseEntity<?> deleteWorker(@PathVariable Long id) {
        try {
            hrService.deleteWorker(id);
            return ResponseEntity.ok(Map.of("message", "Worker deactivated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/workers")
    public ResponseEntity<List<Worker>> getAllWorkers() {
        return ResponseEntity.ok(hrService.getAllActiveWorkers());
    }
    
    @GetMapping("/workers/{id}")
    public ResponseEntity<?> getWorkerById(@PathVariable Long id) {
        try {
            Worker worker = hrService.getWorkerById(id);
            return ResponseEntity.ok(worker);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/workers/search")
    public ResponseEntity<List<Worker>> searchWorkers(@RequestParam String keyword) {
        return ResponseEntity.ok(hrService.searchWorkers(keyword));
    }
    
    // ==================== ATTENDANCE ENDPOINTS ====================
    
    @PostMapping("/attendance/today")
    public ResponseEntity<?> markAttendance(@RequestBody Map<String, Object> request) {
        try {
            Long workerId = Long.valueOf(request.get("workerId").toString());
            LocalDate date = LocalDate.parse(request.get("date").toString());
            LocalTime checkInTime = LocalTime.parse(request.get("checkInTime").toString());
            String status = request.get("status").toString();
            
            Attendance attendance = hrService.markAttendance(workerId, date, checkInTime, status);
            return ResponseEntity.status(HttpStatus.CREATED).body(attendance);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PutMapping("/attendance/{id}/checkout")
    public ResponseEntity<?> updateCheckout(@PathVariable Long id, 
                                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime checkOutTime) {
        try {
            Attendance updated = hrService.updateCheckout(id, checkOutTime);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    @GetMapping("/attendance/date")
public ResponseEntity<List<Attendance>> getAttendanceByDate(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
    try {
        List<Attendance> attendance = attendanceRepository.findByDate(date);
        
        // Force load worker data to avoid lazy loading issues
        for (Attendance att : attendance) {
            if (att.getWorker() != null) {
                att.getWorker().getFullName();
            }
        }
        
        return ResponseEntity.ok(attendance);
    } catch (Exception e) {
        return ResponseEntity.badRequest().build();
    }
}
      
    
    @GetMapping("/attendance/today")
    public ResponseEntity<List<Attendance>> getTodayAttendance() {
        try {
            List<Attendance> attendance = attendanceRepository.findByDate(LocalDate.now());
            
            // Force load worker data to avoid lazy loading issues
            for (Attendance att : attendance) {
                if (att.getWorker() != null) {
                    att.getWorker().getFullName(); // This triggers loading
                }
            }
            
            return ResponseEntity.ok(attendance);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    
    @GetMapping("/attendance/worker/{workerId}")
    public ResponseEntity<List<Attendance>> getWorkerAttendance(
            @PathVariable Long workerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(hrService.getWorkerAttendance(workerId, startDate, endDate));
    }
    
    @PostMapping("/attendance/mark-absent")
    public ResponseEntity<?> markAbsentWorkers(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        try {
            hrService.markAbsentWorkers(date);
            return ResponseEntity.ok(Map.of("message", "Absent workers marked successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    
    
    // ==================== LEAVE REQUEST ENDPOINTS ====================
    
    @PostMapping("/leave-requests")
    public ResponseEntity<?> submitLeaveRequest(@RequestBody LeaveRequest leaveRequest) {
        try {
            LeaveRequest created = hrService.submitLeaveRequest(leaveRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PutMapping("/leave-requests/{id}/approve")
    public ResponseEntity<?> approveLeaveRequest(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            String hrName = request.get("hrName");
            String remarks = request.get("remarks");
            LeaveRequest approved = hrService.approveLeaveRequest(id, hrName, remarks);
            return ResponseEntity.ok(approved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PutMapping("/leave-requests/{id}/reject")
    public ResponseEntity<?> rejectLeaveRequest(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            String hrName = request.get("hrName");
            String remarks = request.get("remarks");
            LeaveRequest rejected = hrService.rejectLeaveRequest(id, hrName, remarks);
            return ResponseEntity.ok(rejected);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/leave-requests/pending")
    public ResponseEntity<List<LeaveRequest>> getPendingLeaveRequests() {
        try {
            List<LeaveRequest> leaves = leaveRequestRepository.findByStatus("Pending");
            
            // Force load worker data
            for (LeaveRequest leave : leaves) {
                if (leave.getWorker() != null) {
                    leave.getWorker().getFullName();
                }
            }
            
            return ResponseEntity.ok(leaves);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/leave-requests/status/{status}")
    public ResponseEntity<List<LeaveRequest>> getLeavesByStatus(@PathVariable String status) {
        try {
            List<LeaveRequest> leaves = leaveRequestRepository.findByStatus(status);
            
            // Force load worker data
            for (LeaveRequest leave : leaves) {
                if (leave.getWorker() != null) {
                    leave.getWorker().getFullName();
                }
            }
            
            return ResponseEntity.ok(leaves);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/leave-requests/worker/{workerId}")
    public ResponseEntity<List<LeaveRequest>> getWorkerLeaveHistory(@PathVariable Long workerId) {
        return ResponseEntity.ok(hrService.getWorkerLeaveHistory(workerId));
    }
    
    // ==================== PAYROLL ENDPOINTS ====================
    
    @PostMapping("/payroll/generate")
    public ResponseEntity<?> generatePayroll(@RequestBody Map<String, Object> request) {
        try {
            Long workerId = Long.valueOf(request.get("workerId").toString());
            Integer month = Integer.valueOf(request.get("month").toString());
            Integer year = Integer.valueOf(request.get("year").toString());
            String hrName = request.get("hrName").toString();
            
            Payroll payroll = hrService.generatePayroll(workerId, month, year, hrName);
            return ResponseEntity.status(HttpStatus.CREATED).body(payroll);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PutMapping("/payroll/{id}")
    public ResponseEntity<?> updatePayroll(@PathVariable Long id, @RequestBody Map<String, Double> request) {
        try {
            Double allowances = request.getOrDefault("allowances", 0.0);
            Double deductions = request.getOrDefault("deductions", 0.0);
            Double overtimePay = request.getOrDefault("overtimePay", 0.0);
            
            Payroll updated = hrService.updatePayroll(id, allowances, deductions, overtimePay);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PutMapping("/payroll/{id}/mark-paid")
    public ResponseEntity<?> markPayrollAsPaid(@PathVariable Long id) {
        try {
            Payroll paid = hrService.markPayrollAsPaid(id);
            return ResponseEntity.ok(paid);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/payroll")
    public ResponseEntity<List<Payroll>> getMonthlyPayroll(@RequestParam Integer month, @RequestParam Integer year) {
        try {
            List<Payroll> payrolls = payrollRepository.findPayrollForMonth(month, year);
            
            // Force load worker data
            for (Payroll payroll : payrolls) {
                if (payroll.getWorker() != null) {
                    payroll.getWorker().getFullName();
                }
            }
            
            return ResponseEntity.ok(payrolls);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/payroll/worker/{workerId}")
    public ResponseEntity<?> getWorkerPayroll(@PathVariable Long workerId, 
                                              @RequestParam Integer month, 
                                              @RequestParam Integer year) {
        try {
            Payroll payroll = hrService.getWorkerPayroll(workerId, month, year);
            return ResponseEntity.ok(payroll);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // ==================== DASHBOARD STATISTICS ====================
    
    @GetMapping("/dashboard/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalActiveWorkers", hrService.getTotalActiveWorkers());
        stats.put("todayPresentCount", hrService.getTodayPresentCount());
        stats.put("pendingLeaveRequests", hrService.getPendingLeaveCount());
        
        LocalDate now = LocalDate.now();
        stats.put("currentMonthPayroll", hrService.getMonthlyPayrollTotal(now.getMonthValue(), now.getYear()));
        
        return ResponseEntity.ok(stats);
    }
}