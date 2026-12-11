package com.cognizant.ems.controller;

import com.cognizant.ems.model.*;
import com.cognizant.ems.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;

@Controller
public class HrController {
    private final EmployeeRepository employees; private final AttendanceRepository attendance;
    private final LeaveRequestRepository leaves; private final PayrollRepository payroll;
    private final PerformanceReviewRepository reviews; private final ActivityLogRepository activities;
    public HrController(EmployeeRepository e,AttendanceRepository a,LeaveRequestRepository l,PayrollRepository p,PerformanceReviewRepository r,ActivityLogRepository al){
        employees=e; attendance=a; leaves=l; payroll=p; reviews=r; activities=al;
    }
    private void log(String c,String m){activities.save(new ActivityLog(c,m));}
    private void common(Model m){m.addAttribute("employees",employees.findByArchivedFalseOrderByIdDesc());}
    @GetMapping({"/","/dashboard"}) public String dashboard(Model m){
        common(m); var active=employees.findByArchivedFalseOrderByIdDesc();
        m.addAttribute("totalEmployees",active.size()); m.addAttribute("activeEmployees",active.stream().filter(e->"Active".equalsIgnoreCase(e.getStatus())).count());
        m.addAttribute("onLeave",active.stream().filter(e->"On Leave".equalsIgnoreCase(e.getStatus())).count());
        m.addAttribute("attendanceToday",attendance.findByAttendanceDateOrderByIdDesc(LocalDate.now()).size());
        m.addAttribute("pendingLeaves",leaves.findAll().stream().filter(x->"Pending".equals(x.getStatus())).count());
        m.addAttribute("recentActivities",activities.findTop100ByOrderByCreatedAtDesc().stream().limit(8).toList());
        return "dashboard";
    }
    @GetMapping("/employees") public String employeeList(@RequestParam(required=false) String q,Model m){
        var list=employees.findByArchivedFalseOrderByIdDesc();
        if(q!=null&&!q.isBlank()) list=list.stream().filter(e->(e.getFullName()+" "+e.getEmail()+" "+e.getDepartment()).toLowerCase().contains(q.toLowerCase())).toList();
        m.addAttribute("employeeList",list); m.addAttribute("q",q); return "employees";
    }
    @GetMapping("/employees/new") public String newEmployee(Model m){m.addAttribute("employee",new Employee());return "employee-form";}
    @GetMapping("/employees/edit/{id}") public String editEmployee(@PathVariable Long id,Model m){m.addAttribute("employee",employees.findById(id).orElseThrow());return "employee-form";}
    @PostMapping("/employees/save") public String saveEmployee(@Valid @ModelAttribute Employee employee,BindingResult br,RedirectAttributes ra){
        if(br.hasErrors()) return "employee-form";
        boolean duplicate=employees.findAll().stream().anyMatch(e->e.getEmail().equalsIgnoreCase(employee.getEmail())&&!Objects.equals(e.getId(),employee.getId()));
        if(duplicate){ra.addFlashAttribute("error","An employee with this email already exists.");return "redirect:/employees";}
        employees.save(employee); log("Employee","Saved employee "+employee.getFullName()); ra.addFlashAttribute("success","Employee saved successfully.");return "redirect:/employees";
    }
    @PostMapping("/employees/{id}/archive") public String archive(@PathVariable Long id,RedirectAttributes ra){Employee e=employees.findById(id).orElseThrow();e.setArchived(true);employees.save(e);log("Employee","Archived "+e.getFullName());ra.addFlashAttribute("success","Employee archived.");return "redirect:/employees";}
    @PostMapping("/employees/{id}/restore") public String restore(@PathVariable Long id){Employee e=employees.findById(id).orElseThrow();e.setArchived(false);employees.save(e);log("Employee","Restored "+e.getFullName());return "redirect:/employees/archived";}
    @GetMapping("/employees/archived") public String archived(Model m){m.addAttribute("employeeList",employees.findByArchivedTrueOrderByIdDesc());return "archived";}
    @GetMapping(value="/employees/export.csv",produces="text/csv") @ResponseBody public ResponseEntity<String> exportEmployees(){
        StringBuilder b=new StringBuilder("ID,First Name,Last Name,Email,Phone,Department,Designation,City,Salary,Status,Join Date\n");
        for(Employee e:employees.findByArchivedFalseOrderByIdDesc()) b.append(e.getId()).append(',').append(csv(e.getFirstName())).append(',').append(csv(e.getLastName())).append(',').append(csv(e.getEmail())).append(',').append(csv(e.getPhone())).append(',').append(csv(e.getDepartment())).append(',').append(csv(e.getDesignation())).append(',').append(csv(e.getCity())).append(',').append(e.getSalary()).append(',').append(csv(e.getStatus())).append(',').append(e.getJoinDate()).append('\n');
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=employees.csv").contentType(MediaType.parseMediaType("text/csv")).body(b.toString());
    }
    private String csv(String s){return "\""+(s==null?"":s.replace("\"","\"\""))+"\"";}
    @GetMapping("/bulk") public String bulk(){return "bulk";}
    @PostMapping("/bulk/import") public String importCsv(@RequestParam("file") MultipartFile file,RedirectAttributes ra){
        if(file.isEmpty()){ra.addFlashAttribute("error","Choose a CSV file.");return "redirect:/bulk";}
        int count=0;
        try(BufferedReader br=new BufferedReader(new InputStreamReader(file.getInputStream(),StandardCharsets.UTF_8))){
            String line; boolean header=true;
            while((line=br.readLine())!=null){if(header){header=false;continue;} if(line.isBlank())continue;
                String[] x=line.split(",",-1); if(x.length<11)continue;
                Employee e=new Employee();e.setFirstName(x[0].trim());e.setLastName(x[1].trim());e.setEmail(x[2].trim());
                if(employees.findAll().stream().anyMatch(z->z.getEmail().equalsIgnoreCase(e.getEmail())))continue;
                e.setPhone(x[3].trim());e.setDepartment(x[4].trim());e.setDesignation(x[5].trim());e.setCity(x[6].trim());
                e.setSalary(new BigDecimal(x[7].trim()));e.setStatus(x[8].trim());e.setEmploymentType(x[9].trim());e.setJoinDate(LocalDate.parse(x[10].trim()));
                employees.save(e);count++;
            }
        }catch(Exception ex){ra.addFlashAttribute("error","Import failed. Check CSV columns and date format (yyyy-MM-dd).");return "redirect:/bulk";}
        log("Bulk Import","Imported "+count+" employee records");ra.addFlashAttribute("success","Imported "+count+" employees.");return "redirect:/employees";
    }
    @GetMapping("/attendance") public String attendance(Model m){common(m);m.addAttribute("records",attendance.findAllByOrderByAttendanceDateDesc());m.addAttribute("today",LocalDate.now());return "attendance";}
    @PostMapping("/attendance/save") public String saveAttendance(@RequestParam Long employeeId,@RequestParam LocalDate attendanceDate,@RequestParam String status,@RequestParam(required=false) String checkIn,@RequestParam(required=false) String checkOut,@RequestParam(required=false) String notes,RedirectAttributes ra){
        Employee e=employees.findById(employeeId).orElseThrow();if(e.isArchived()){ra.addFlashAttribute("error","Archived employees cannot be marked.");return "redirect:/attendance";}
        if(attendanceDate.isAfter(LocalDate.now())){ra.addFlashAttribute("error","Future attendance cannot be recorded.");return "redirect:/attendance";}
        Attendance a=attendance.findByAttendanceDateOrderByIdDesc(attendanceDate).stream().filter(x->x.getEmployee().getId().equals(employeeId)).findFirst().orElse(new Attendance());
        a.setEmployee(e);a.setAttendanceDate(attendanceDate);a.setStatus(status);a.setNotes(notes);
        if(checkIn!=null&&!checkIn.isBlank())a.setCheckIn(LocalTime.parse(checkIn));
        if(checkOut!=null&&!checkOut.isBlank())a.setCheckOut(LocalTime.parse(checkOut));
        if(a.getCheckIn()!=null&&a.getCheckOut()!=null&&a.getCheckOut().isBefore(a.getCheckIn())){ra.addFlashAttribute("error","Check-out cannot be before check-in.");return "redirect:/attendance";}
        attendance.save(a);log("Attendance","Updated attendance for "+e.getFullName()+" on "+attendanceDate);ra.addFlashAttribute("success","Attendance saved.");return "redirect:/attendance";
    }
    @GetMapping("/leaves") public String leavePage(Model m){common(m);m.addAttribute("leaveList",leaves.findAllByOrderByAppliedOnDesc());return "leaves";}
    @PostMapping("/leaves/save") public String saveLeave(@RequestParam Long employeeId,@RequestParam String leaveType,@RequestParam LocalDate startDate,@RequestParam LocalDate endDate,@RequestParam(required=false) String reason,RedirectAttributes ra){
        if(endDate.isBefore(startDate)){ra.addFlashAttribute("error","End date must be on or after start date.");return "redirect:/leaves";}
        LeaveRequest l=new LeaveRequest();l.setEmployee(employees.findById(employeeId).orElseThrow());l.setLeaveType(leaveType);l.setStartDate(startDate);l.setEndDate(endDate);l.setReason(reason);leaves.save(l);log("Leave","Leave requested by "+l.getEmployee().getFullName());return "redirect:/leaves";
    }
    @PostMapping("/leaves/{id}/{decision}") public String decideLeave(@PathVariable Long id,@PathVariable String decision,RedirectAttributes ra){
        LeaveRequest l=leaves.findById(id).orElseThrow();if(!List.of("approve","reject").contains(decision))throw new IllegalArgumentException("Invalid decision");
        l.setStatus(decision.equals("approve")?"Approved":"Rejected");leaves.save(l);
        if(decision.equals("approve")){l.getEmployee().setStatus("On Leave");employees.save(l.getEmployee());}
        log("Leave",l.getStatus()+" leave request #"+id);return "redirect:/leaves";
    }
    @GetMapping("/payroll") public String payrollPage(Model m){common(m);m.addAttribute("payrollList",payroll.findAllByOrderByPayPeriodDesc());return "payroll";}
    @PostMapping("/payroll/save") public String savePayroll(@RequestParam Long employeeId,@RequestParam String payPeriod,@RequestParam BigDecimal basicSalary,@RequestParam(defaultValue="0") BigDecimal allowances,@RequestParam(defaultValue="0") BigDecimal deductions,@RequestParam String status,RedirectAttributes ra){
        if(basicSalary.signum()<0||allowances.signum()<0||deductions.signum()<0||deductions.compareTo(basicSalary.add(allowances))>0){ra.addFlashAttribute("error","Enter valid non-negative payroll amounts; deductions cannot exceed gross pay.");return "redirect:/payroll";}
        Payroll p=new Payroll();p.setEmployee(employees.findById(employeeId).orElseThrow());p.setPayPeriod(payPeriod);p.setBasicSalary(basicSalary);p.setAllowances(allowances);p.setDeductions(deductions);p.setNetPay(basicSalary.add(allowances).subtract(deductions));p.setStatus(status);payroll.save(p);log("Payroll","Payroll record created for "+p.getEmployee().getFullName());return "redirect:/payroll";
    }
    @GetMapping("/performance") public String performancePage(Model m){common(m);m.addAttribute("reviews",reviews.findAllByOrderByReviewDateDesc());return "performance";}
    @PostMapping("/performance/save") public String saveReview(@RequestParam Long employeeId,@RequestParam LocalDate reviewDate,@RequestParam String reviewPeriod,@RequestParam Integer rating,@RequestParam(required=false) String feedback,@RequestParam(required=false) String goals,RedirectAttributes ra){
        if(rating<1||rating>5){ra.addFlashAttribute("error","Rating must be between 1 and 5.");return "redirect:/performance";}
        PerformanceReview r=new PerformanceReview();r.setEmployee(employees.findById(employeeId).orElseThrow());r.setReviewDate(reviewDate);r.setReviewPeriod(reviewPeriod);r.setRating(rating);r.setFeedback(feedback);r.setGoals(goals);reviews.save(r);log("Performance","Review saved for "+r.getEmployee().getFullName());return "redirect:/performance";
    }
    @GetMapping("/activities") public String activityPage(Model m){m.addAttribute("activities",activities.findTop100ByOrderByCreatedAtDesc());return "activities";}
    @GetMapping("/reports") public String reports(Model m){
        var es=employees.findByArchivedFalseOrderByIdDesc();m.addAttribute("employeeCount",es.size());
        m.addAttribute("attendanceCount",attendance.count());m.addAttribute("leaveCount",leaves.count());m.addAttribute("payrollCount",payroll.count());m.addAttribute("reviewCount",reviews.count());
        m.addAttribute("departmentCount",es.stream().map(Employee::getDepartment).distinct().count());return "reports";
    }
    @ExceptionHandler(Exception.class) public String handle(Exception ex,RedirectAttributes ra){ra.addFlashAttribute("error","Request could not be completed: "+(ex.getMessage()==null?"Please check your input.":ex.getMessage()));return "redirect:/";}
}
