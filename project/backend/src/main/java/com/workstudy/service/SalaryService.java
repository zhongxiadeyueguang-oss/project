package com.workstudy.service;

import com.workstudy.common.BusinessException;
import com.workstudy.common.PageSupport;
import com.workstudy.entity.Attendance;
import com.workstudy.entity.Job;
import com.workstudy.entity.JobApplication;
import com.workstudy.entity.SalaryRecord;
import com.workstudy.entity.User;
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
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SalaryService {

    private final SalaryRecordRepository salaryRecordRepository;
    private final JobApplicationRepository applicationRepository;
    private final AttendanceRepository attendanceRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final MessageService messageService;
    private final AuditLogService auditLogService;

    public Map<String, Object> mine() {
        requireStudent();
        Long studentId = UserContext.requireUserId();
        List<SalaryRecord> list = salaryRecordRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        fillDisplay(list, null);
        Map<String, Object> data = PageSupport.result(list);
        data.put("summary", summary(list));
        return data;
    }

    public Map<String, Object> jobSalary(Long jobId) {
        requireEmployer();
        Job job = loadOwnedJob(jobId);
        List<SalaryRecord> list = salaryRecordRepository.findByJobIdOrderByCreatedAtDesc(jobId);
        fillDisplay(list, job.getTitle());
        Map<String, Object> data = PageSupport.result(list);
        data.put("summary", summary(list));
        data.put("jobTitle", job.getTitle());
        data.put("salaryType", job.getSalaryType());
        data.put("salaryAmount", job.getSalaryAmount());
        data.put("salaryUnit", job.getSalaryUnit());
        return data;
    }

    @Transactional
    public Map<String, Object> generate(Long jobId, String period) {
        requireEmployer();
        Job job = loadOwnedJob(jobId);
        String month = period == null ? "" : period.trim();
        if (!month.matches("\\d{4}-\\d{2}")) {
            throw new BusinessException("结算月份格式应为 yyyy-MM，例如 2026-10");
        }
        YearMonth yearMonth;
        try {
            yearMonth = YearMonth.parse(month);
        } catch (Exception e) {
            throw new BusinessException("结算月份不正确");
        }
        List<JobApplication> applications = applicationRepository.findByJobIdOrderByCreatedAtDesc(jobId);
        BigDecimal defaultRate = job.getSalaryAmount() == null ? BigDecimal.ZERO : job.getSalaryAmount();
        int generated = 0;
        for (JobApplication application : applications) {
            if (!"HIRED".equals(application.getStatus()) && !"COMPLETED".equals(application.getStatus())
                    && !"RESIGNED".equals(application.getStatus())) {
                continue;
            }
            int minutes = attendanceRepository.findByApplicationId(application.getId()).stream()
                    .filter(a -> a.getCheckInTime() != null && YearMonth.from(a.getCheckInTime()).equals(yearMonth))
                    .filter(a -> a.getDurationMinutes() != null)
                    .mapToInt(Attendance::getDurationMinutes)
                    .sum();
            if (minutes <= 0) {
                continue;
            }
            // 结算工时按半小时取整：不足15分钟计0，15~45分钟计0.5小时，45分钟及以上按半小时进位
            int settledMinutes = ((minutes + 15) / 30) * 30;
            if (settledMinutes <= 0) {
                continue;
            }
            BigDecimal hours = BigDecimal.valueOf(settledMinutes).divide(BigDecimal.valueOf(60), 1, RoundingMode.HALF_UP);
            Optional<SalaryRecord> existing = salaryRecordRepository.findByApplicationIdAndPeriod(application.getId(), month);
            if (existing.isPresent() && "PAID".equals(existing.get().getStatus())) {
                continue;
            }
            SalaryRecord record = existing.orElseGet(SalaryRecord::new);
            if (record.getId() == null) {
                record.setApplicationId(application.getId());
                record.setJobId(application.getJobId());
                record.setStudentId(application.getStudentId());
                record.setEmployerId(application.getEmployerId());
                record.setPeriod(month);
                record.setCreatedAt(LocalDateTime.now());
            }
            record.setHours(hours);
            record.setRate(defaultRate);
            record.setAmount(hours.multiply(defaultRate).setScale(2, RoundingMode.HALF_UP));
            record.setStatus("PENDING");
            salaryRecordRepository.save(record);
            generated++;
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("period", month);
        data.put("generated", generated);
        auditLogService.record(jobId, job.getTitle(), "SALARY_GENERATE",
                month + " 生成 " + generated + " 条结算记录");
        return data;
    }

    @Transactional
    public SalaryRecord pay(Long id) {
        requireEmployer();
        Long employerId = UserContext.requireUserId();
        SalaryRecord record = salaryRecordRepository.findById(id)
                .orElseThrow(() -> new BusinessException("薪资记录不存在"));
        if (!record.getEmployerId().equals(employerId)) {
            throw new BusinessException("无权操作该薪资记录");
        }
        if (!"PENDING".equals(record.getStatus())) {
            throw new BusinessException("该薪资已支付，请勿重复操作");
        }
        record.setStatus("PAID");
        record.setPaidAt(LocalDateTime.now());
        salaryRecordRepository.save(record);
        String title = jobRepository.findById(record.getJobId()).map(Job::getTitle).orElse("岗位");
        auditLogService.record(record.getJobId(), title, "SALARY_PAY",
                record.getPeriod() + " 薪资 " + record.getAmount() + " 元已发放");
        messageService.send(record.getStudentId(), employerId, "薪资发放通知",
                "你在岗位《" + title + "》的 " + record.getPeriod() + " 薪资 "
                        + record.getAmount() + " 元已发放，请查收。", "SALARY");
        return record;
    }

    private void fillDisplay(List<SalaryRecord> list, String jobTitle) {
        for (SalaryRecord record : list) {
            record.setJobTitle(jobTitle != null ? jobTitle
                    : jobRepository.findById(record.getJobId()).map(Job::getTitle).orElse(null));
            record.setStudentName(userRepository.findById(record.getStudentId())
                    .map(User::getRealName).orElse(null));
        }
    }

    private Map<String, Object> summary(List<SalaryRecord> list) {
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal paid = BigDecimal.ZERO;
        BigDecimal pending = BigDecimal.ZERO;
        BigDecimal hours = BigDecimal.ZERO;
        for (SalaryRecord record : list) {
            BigDecimal amount = record.getAmount() == null ? BigDecimal.ZERO : record.getAmount();
            total = total.add(amount);
            if ("PAID".equals(record.getStatus())) {
                paid = paid.add(amount);
            } else {
                pending = pending.add(amount);
            }
            if (record.getHours() != null) {
                hours = hours.add(record.getHours());
            }
        }
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("totalAmount", total.setScale(2, RoundingMode.HALF_UP));
        map.put("paidAmount", paid.setScale(2, RoundingMode.HALF_UP));
        map.put("pendingAmount", pending.setScale(2, RoundingMode.HALF_UP));
        map.put("totalHours", hours.setScale(1, RoundingMode.HALF_UP));
        return map;
    }

    private Job loadOwnedJob(Long jobId) {
        Long employerId = UserContext.requireUserId();
        Job job = jobRepository.findById(jobId).orElseThrow(() -> new BusinessException("岗位不存在或已被删除"));
        if (!job.getEmployerId().equals(employerId)) {
            throw new BusinessException("无权查看该岗位的薪资记录");
        }
        return job;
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
