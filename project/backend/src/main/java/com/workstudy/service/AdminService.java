package com.workstudy.service;

import com.workstudy.common.BusinessException;
import com.workstudy.common.DtoUtil;
import com.workstudy.common.PageSupport;
import com.workstudy.dto.AuditRequest;
import com.workstudy.entity.Attendance;
import com.workstudy.entity.AuditLog;
import com.workstudy.entity.Job;
import com.workstudy.entity.SalaryRecord;
import com.workstudy.entity.User;
import com.workstudy.repository.AttendanceRepository;
import com.workstudy.repository.AuditLogRepository;
import com.workstudy.repository.JobApplicationRepository;
import com.workstudy.repository.JobRepository;
import com.workstudy.repository.SalaryRecordRepository;
import com.workstudy.repository.StudentProfileRepository;
import com.workstudy.repository.UserRepository;
import com.workstudy.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final SalaryRecordRepository salaryRecordRepository;
    private final AuditLogRepository auditLogRepository;
    private final AttendanceRepository attendanceRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final MessageService messageService;
    private final AuditLogService auditLogService;
    private final EmployerNameService employerNameService;

    public Map<String, Object> dashboard() {
        requireAdmin();
        Map<String, Object> data = new LinkedHashMap<>();
        long userCount = userRepository.count();
        long studentCount = userRepository.countByRole("STUDENT");
        long employerCount = userRepository.countByRole("EMPLOYER");
        long publishedCount = jobRepository.countByStatus("PUBLISHED");
        long pendingCount = jobRepository.countByStatus("PENDING");
        long applicationCount = applicationRepository.count();
        long hireCount = applicationRepository.countByStatus("HIRED");
        List<SalaryRecord> salaryRecords = salaryRecordRepository.findAll();
        BigDecimal totalSalary = salaryRecords.stream()
                .filter(s -> "PAID".equals(s.getStatus()) && s.getAmount() != null)
                .map(SalaryRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        List<Attendance> attendances = attendanceRepository.findAll();
        int totalMinutes = attendances.stream()
                .filter(a -> a.getDurationMinutes() != null)
                .mapToInt(Attendance::getDurationMinutes)
                .sum();

        data.put("userCount", userCount);
        data.put("studentCount", studentCount);
        data.put("employerCount", employerCount);
        data.put("jobCount", publishedCount);
        data.put("pendingJobCount", pendingCount);
        data.put("applicationCount", applicationCount);
        data.put("hireCount", hireCount);
        data.put("totalSalary", totalSalary);
        data.put("totalHours", BigDecimal.valueOf(totalMinutes)
                .divide(BigDecimal.valueOf(60), 1, RoundingMode.HALF_UP));
        data.put("recentJobs", recentJobs());
        data.put("recentLogs", auditLogRepository.findAll(
                PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdAt"))).getContent());
        data.put("categoryStats", categoryStats());
        data.put("collegeDistribution", collegeDistribution());
        data.put("monthlyTrend", monthlyTrend(attendances, salaryRecords));
        return data;
    }

    public Map<String, Object> users(String role, String keyword, String college, int status, int page, int size) {
        requireAdmin();
        Page<User> result = userRepository.search(DtoUtil.nz(role), DtoUtil.nz(keyword), DtoUtil.nz(college), status,
                PageRequest.of(Math.max(page - 1, 0), Math.max(size, 1), Sort.by(Sort.Direction.DESC, "createdAt")));
        List<Map<String, Object>> list = result.getContent().stream()
                .map(this::userRow)
                .collect(Collectors.toList());
        return PageSupport.result(result.getTotalElements(), list);
    }

    private Map<String, Object> userRow(User user) {
        Map<String, Object> map = DtoUtil.userMap(user);
        studentProfileRepository.findByUserId(user.getId()).ifPresent(profile -> {
            map.put("studentNo", profile.getStudentNo());
            map.put("college", profile.getCollege());
            map.put("major", profile.getMajor());
        });
        return map;
    }

    @Transactional
    public Map<String, Object> updateUserStatus(Long id, Integer status) {
        Long adminId = requireAdmin();
        if (status == null || (!Integer.valueOf(0).equals(status) && !Integer.valueOf(1).equals(status))) {
            throw new BusinessException("账号状态只能是 1（正常）或 0（禁用）");
        }
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在或已被删除"));
        if (user.getId().equals(adminId)) {
            throw new BusinessException("不能修改当前登录账号的状态");
        }
        user.setStatus(status);
        userRepository.save(user);
        return DtoUtil.userMap(user);
    }

    public Map<String, Object> jobs(String status, String keyword, int page, int size) {
        requireAdmin();
        Page<Job> result = jobRepository.adminSearch(DtoUtil.nz(status), DtoUtil.nz(keyword),
                PageRequest.of(Math.max(page - 1, 0), Math.max(size, 1), Sort.by(Sort.Direction.DESC, "createdAt")));
        for (Job job : result.getContent()) {
            employerNameService.fill(job);
            long applications = applicationRepository.countByJobId(job.getId());
            long hired = applicationRepository.countByJobIdAndStatus(job.getId(), "HIRED");
            job.setApplicationCount((int) applications);
            job.setHiredCount((int) hired);
            job.setRemaining(Math.max((job.getHeadcount() == null ? 0 : job.getHeadcount()) - (int) hired, 0));
        }
        return PageSupport.result(result.getTotalElements(), result.getContent());
    }

    @Transactional
    public Job audit(Long id, AuditRequest request) {
        Long adminId = requireAdmin();
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new BusinessException("用户不存在或已被删除"));
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new BusinessException("岗位不存在或已被删除"));
        boolean approve = Boolean.TRUE.equals(request.getApprove());
        String reason = DtoUtil.nz(request.getReason()).trim();
        if (!approve && reason.isEmpty()) {
            throw new BusinessException("请填写驳回理由");
        }
        LocalDateTime now = LocalDateTime.now();
        if (approve) {
            job.setStatus("PUBLISHED");
            job.setRejectReason(null);
        } else {
            job.setStatus("REJECTED");
            job.setRejectReason(reason);
        }
        job.setAuditTime(now);
        jobRepository.save(job);

        AuditLog log = new AuditLog();
        log.setJobId(job.getId());
        log.setObjectTitle(job.getTitle());
        log.setOperatorId(adminId);
        log.setOperatorName(admin.getRealName());
        log.setAction(approve ? "PASS" : "REJECT");
        log.setReason(approve
                ? (reason.isEmpty() ? "岗位信息完整，审核通过" : reason)
                : job.getRejectReason());
        log.setCreatedAt(now);
        auditLogRepository.save(log);
        messageService.send(job.getEmployerId(), adminId, "岗位审核结果通知",
                approve
                        ? "你发布的岗位《" + job.getTitle() + "》已通过审核并上架。"
                        : "你发布的岗位《" + job.getTitle() + "》未通过审核：" + job.getRejectReason(),
                "AUDIT");
        employerNameService.fill(job);
        return job;
    }

    public Map<String, Object> logs(int page, int size) {
        requireAdmin();
        Page<AuditLog> result = auditLogRepository.findAll(
                PageRequest.of(Math.max(page - 1, 0), Math.max(size, 1), Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageSupport.result(result.getTotalElements(), result.getContent());
    }

    private List<Job> recentJobs() {
        List<Job> jobs = jobRepository.findAll(
                PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdAt"))).getContent();
        jobs.forEach(employerNameService::fill);
        return jobs;
    }

    private List<Map<String, Object>> collegeDistribution() {
        Map<String, Long> counts = studentProfileRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        p -> p.getCollege() == null || p.getCollege().isBlank() ? "未填写" : p.getCollege(),
                        LinkedHashMap::new, Collectors.counting()));
        List<Map<String, Object>> list = new ArrayList<>();
        counts.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .forEach(e -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("name", e.getKey());
                    item.put("value", e.getValue());
                    list.add(item);
                });
        return list;
    }

    private List<Map<String, Object>> monthlyTrend(List<Attendance> attendances, List<SalaryRecord> salaryRecords) {
        List<Map<String, Object>> list = new ArrayList<>();
        YearMonth current = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            YearMonth month = current.minusMonths(i);
            int minutes = attendances.stream()
                    .filter(a -> a.getCheckInTime() != null && YearMonth.from(a.getCheckInTime()).equals(month))
                    .filter(a -> a.getDurationMinutes() != null)
                    .mapToInt(Attendance::getDurationMinutes)
                    .sum();
            BigDecimal amount = salaryRecords.stream()
                    .filter(s -> "PAID".equals(s.getStatus()) && s.getPaidAt() != null
                            && YearMonth.from(s.getPaidAt()).equals(month))
                    .map(s -> s.getAmount() == null ? BigDecimal.ZERO : s.getAmount())
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .setScale(2, RoundingMode.HALF_UP);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("period", month.toString());
            item.put("hours", BigDecimal.valueOf(minutes)
                    .divide(BigDecimal.valueOf(60), 1, RoundingMode.HALF_UP));
            item.put("amount", amount);
            list.add(item);
        }
        return list;
    }

    private List<Map<String, Object>> categoryStats() {
        List<Job> published = jobRepository.findByStatusOrderByCreatedAtDesc("PUBLISHED");
        Map<String, Long> counts = published.stream()
                .collect(Collectors.groupingBy(j -> j.getCategory() == null ? "其他" : j.getCategory(),
                        LinkedHashMap::new, Collectors.counting()));
        List<Map<String, Object>> list = new ArrayList<>();
        counts.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .forEach(e -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("name", e.getKey());
                    item.put("value", e.getValue());
                    list.add(item);
                });
        return list;
    }

    private Long requireAdmin() {
        Long userId = UserContext.requireUserId();
        if (!"ADMIN".equals(UserContext.requireRole())) {
            throw new BusinessException("仅管理员可以执行该操作");
        }
        return userId;
    }
}
