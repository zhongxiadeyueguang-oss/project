package com.workstudy.service;

import com.workstudy.common.BusinessException;
import com.workstudy.common.PageSupport;
import com.workstudy.dto.AttendanceRegisterRequest;
import com.workstudy.entity.Attendance;
import com.workstudy.entity.Job;
import com.workstudy.entity.JobApplication;
import com.workstudy.entity.SalaryRecord;
import com.workstudy.repository.AttendanceRepository;
import com.workstudy.repository.JobApplicationRepository;
import com.workstudy.repository.JobRepository;
import com.workstudy.repository.SalaryRecordRepository;
import com.workstudy.repository.UserRepository;
import com.workstudy.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final SalaryRecordRepository salaryRecordRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final EmployerNameService employerNameService;

    @Transactional
    public Attendance checkIn(Long applicationId) {
        requireStudent();
        Long studentId = UserContext.requireUserId();
        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new BusinessException("申请记录不存在"));
        if (!application.getStudentId().equals(studentId)) {
            throw new BusinessException("只能对自己的录用岗位打卡");
        }
        if (!"HIRED".equals(application.getStatus())) {
            throw new BusinessException("仅已录用岗位可以打卡");
        }
        List<Attendance> todayRecords = todayRecords(applicationId);
        for (Attendance record : todayRecords) {
            if (record.getCheckOutTime() == null) {
                throw new BusinessException("你今天已经签到过了，请先签退");
            }
        }
        if (!todayRecords.isEmpty()) {
            throw new BusinessException("你今天已经完成打卡，请勿重复签到");
        }
        Attendance attendance = new Attendance();
        attendance.setApplicationId(application.getId());
        attendance.setJobId(application.getJobId());
        attendance.setStudentId(studentId);
        attendance.setEmployerId(application.getEmployerId());
        attendance.setCheckInTime(LocalDateTime.now());
        attendance.setStatus("CHECKED_IN");
        return attendanceRepository.save(attendance);
    }

    @Transactional
    public Attendance checkOut(Long applicationId) {
        requireStudent();
        Long studentId = UserContext.requireUserId();
        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new BusinessException("申请记录不存在"));
        if (!application.getStudentId().equals(studentId)) {
            throw new BusinessException("只能对自己的录用岗位打卡");
        }
        List<Attendance> todayRecords = todayRecords(applicationId);
        Attendance open = todayRecords.stream()
                .filter(r -> r.getCheckOutTime() == null)
                .findFirst()
                .orElse(null);
        if (open == null) {
            if (todayRecords.isEmpty()) {
                throw new BusinessException("请先签到再签退");
            }
            throw new BusinessException("你今天已经签退过了");
        }
        LocalDateTime now = LocalDateTime.now();
        open.setCheckOutTime(now);
        long minutes = Duration.between(open.getCheckInTime(), now).toMinutes();
        if (minutes < 0) {
            minutes = 0;
        }
        open.setDurationMinutes((int) minutes);
        if (minutes < 30) {
            open.setStatus("ABNORMAL");
            open.setNote("单次工时不足 30 分钟，已标记为异常");
        } else {
            open.setStatus("FINISHED");
        }
        return attendanceRepository.save(open);
    }

    @Transactional
    public Attendance register(AttendanceRegisterRequest request) {
        requireEmployer();
        Long employerId = UserContext.requireUserId();
        JobApplication application = applicationRepository.findById(request.getApplicationId())
                .orElseThrow(() -> new BusinessException("申请记录不存在"));
        if (!application.getEmployerId().equals(employerId)) {
            throw new BusinessException("只能登记本岗位已录用学生的考勤");
        }
        if (!"HIRED".equals(application.getStatus()) && !"COMPLETED".equals(application.getStatus())
                && !"RESIGNED".equals(application.getStatus())) {
            throw new BusinessException("仅已录用、已完成或已辞职学生可以登记考勤");
        }
        LocalDateTime start;
        LocalDateTime end;
        try {
            LocalDate date = LocalDate.parse(request.getWorkDate().trim());
            start = LocalDateTime.of(date, LocalTime.parse(request.getStartTime().trim()));
            end = LocalDateTime.of(date, LocalTime.parse(request.getEndTime().trim()));
        } catch (DateTimeParseException e) {
            throw new BusinessException("考勤日期或时间格式不正确");
        }
        if (!end.isAfter(start)) {
            throw new BusinessException("结束时间必须晚于开始时间");
        }
        if (start.isAfter(LocalDateTime.now())) {
            throw new BusinessException("不能登记尚未开始的考勤");
        }
        boolean duplicated = attendanceRepository.findByApplicationId(application.getId()).stream()
                .anyMatch(a -> a.getCheckInTime() != null && a.getCheckInTime().toLocalDate().equals(start.toLocalDate()));
        if (duplicated) {
            throw new BusinessException("该学生当天已有考勤记录");
        }
        long minutes = Duration.between(start, end).toMinutes();
        String note = request.getNote() == null ? "" : request.getNote().trim();
        Attendance attendance = new Attendance();
        attendance.setApplicationId(application.getId());
        attendance.setJobId(application.getJobId());
        attendance.setStudentId(application.getStudentId());
        attendance.setEmployerId(application.getEmployerId());
        attendance.setCheckInTime(start);
        attendance.setCheckOutTime(end);
        attendance.setDurationMinutes((int) minutes);
        if (minutes < 30) {
            attendance.setStatus("ABNORMAL");
            attendance.setNote(note.isEmpty() ? "单次工时不足 30 分钟，已标记为异常" : "单次工时不足 30 分钟；" + note);
        } else {
            attendance.setStatus("FINISHED");
            attendance.setNote(note.isEmpty() ? "由岗位负责人补登" : note);
        }
        userRepository.findById(application.getStudentId())
                .ifPresent(u -> attendance.setStudentName(u.getRealName()));
        Attendance saved = attendanceRepository.save(attendance);
        String title = jobRepository.findById(application.getJobId()).map(Job::getTitle).orElse("岗位");
        auditLogService.record(application.getJobId(), title, "ATTENDANCE_REGISTER",
                "补登 " + start.toLocalDate() + " 考勤，工时 " + minutes + " 分钟");
        return saved;
    }

    public Map<String, Object> mine() {
        requireStudent();
        Long studentId = UserContext.requireUserId();
        List<Attendance> list = attendanceRepository.findByStudentIdOrderByCheckInTimeDesc(studentId);
        for (Attendance record : list) {
            jobRepository.findById(record.getJobId()).ifPresent(job -> record.setJobTitle(job.getTitle()));
        }
        LocalDate today = LocalDate.now();
        List<Attendance> todayRecords = list.stream()
                .filter(a -> a.getCheckInTime() != null && a.getCheckInTime().toLocalDate().equals(today))
                .toList();
        Map<String, Object> todayStatus = null;
        int todayMinutes = 0;
        if (!todayRecords.isEmpty()) {
            Attendance latest = todayRecords.get(0);
            todayStatus = new LinkedHashMap<>();
            todayStatus.put("applicationId", latest.getApplicationId());
            todayStatus.put("jobId", latest.getJobId());
            todayStatus.put("jobTitle", latest.getJobTitle());
            todayStatus.put("hasCheckIn", true);
            todayStatus.put("hasCheckOut", latest.getCheckOutTime() != null);
            todayStatus.put("checkInTime", latest.getCheckInTime());
            todayStatus.put("checkOutTime", latest.getCheckOutTime());
            todayStatus.put("durationMinutes", latest.getDurationMinutes());
            todayStatus.put("status", latest.getStatus());
            todayStatus.put("date", today.toString());
        }
        for (Attendance record : todayRecords) {
            if (record.getDurationMinutes() != null) {
                todayMinutes += record.getDurationMinutes();
            }
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", list.size());
        data.put("list", list);
        data.put("todayStatus", todayStatus);
        data.put("todayHours", BigDecimal.valueOf(todayMinutes).divide(BigDecimal.valueOf(60), 1, RoundingMode.HALF_UP));
        return data;
    }

    public Map<String, Object> jobRecords(Long jobId) {
        requireEmployer();
        Long employerId = UserContext.requireUserId();
        Job job = jobRepository.findById(jobId).orElseThrow(() -> new BusinessException("岗位不存在或已被删除"));
        if (!job.getEmployerId().equals(employerId)) {
            throw new BusinessException("无权查看该岗位的考勤记录");
        }
        List<Attendance> list = attendanceRepository.findByJobIdOrderByCheckInTimeDesc(jobId);
        for (Attendance record : list) {
            record.setJobTitle(job.getTitle());
            userRepository.findById(record.getStudentId())
                    .ifPresent(u -> record.setStudentName(u.getRealName()));
        }
        Map<String, Object> data = PageSupport.result(list);
        data.put("jobTitle", job.getTitle());
        return data;
    }

    public List<Map<String, Object>> employments() {
        requireStudent();
        Long studentId = UserContext.requireUserId();
        List<JobApplication> applications = applicationRepository.findByStudentIdAndStatusIn(studentId, List.of("HIRED"));
        List<Map<String, Object>> list = new ArrayList<>();
        for (JobApplication application : applications) {
            Job job = jobRepository.findById(application.getJobId()).orElse(null);
            int minutes = attendanceRepository.findByApplicationId(application.getId()).stream()
                    .filter(a -> a.getDurationMinutes() != null)
                    .mapToInt(Attendance::getDurationMinutes)
                    .sum();
            BigDecimal paid = salaryRecordRepository.findByApplicationId(application.getId()).stream()
                    .filter(s -> "PAID".equals(s.getStatus()) && s.getAmount() != null)
                    .map(SalaryRecord::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("applicationId", application.getId());
            item.put("jobId", application.getJobId());
            item.put("jobTitle", job == null ? null : job.getTitle());
            item.put("employerName", job == null ? null : employerNameService.resolve(job.getEmployerId()));
            item.put("totalHours", BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 1, RoundingMode.HALF_UP));
            item.put("paidAmount", paid.setScale(2, RoundingMode.HALF_UP));
            list.add(item);
        }
        return list;
    }

    private List<Attendance> todayRecords(Long applicationId) {
        LocalDate today = LocalDate.now();
        List<Attendance> records = attendanceRepository.findByApplicationIdOrderByCheckInTimeDesc(applicationId);
        return records.stream()
                .filter(r -> r.getCheckInTime() != null && r.getCheckInTime().toLocalDate().equals(today))
                .toList();
    }

    private void requireStudent() {
        if (!"STUDENT".equals(UserContext.requireRole())) {
            throw new BusinessException("仅学生账号可以执行该操作");
        }
    }

    private void requireEmployer() {
        if (!"EMPLOYER".equals(UserContext.requireRole())) {
            throw new BusinessException("仅岗位负责人账号可以执行该操作");
        }
    }
}
