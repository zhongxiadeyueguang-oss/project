package com.workstudy.service;

import com.workstudy.common.BusinessException;
import com.workstudy.common.DtoUtil;
import com.workstudy.common.PageSupport;
import com.workstudy.dto.ApplicationRequest;
import com.workstudy.entity.Job;
import com.workstudy.entity.JobApplication;
import com.workstudy.entity.StudentProfile;
import com.workstudy.entity.User;
import com.workstudy.repository.AttendanceRepository;
import com.workstudy.repository.JobApplicationRepository;
import com.workstudy.repository.JobRepository;
import com.workstudy.repository.StudentProfileRepository;
import com.workstudy.repository.UserRepository;
import com.workstudy.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_APPROVED = "APPROVED";
    private static final String STATUS_REJECTED = "REJECTED";
    private static final String STATUS_HIRED = "HIRED";
    private static final String STATUS_COMPLETED = "COMPLETED";
    private static final String STATUS_RESIGNED = "RESIGNED";
    private static final String STATUS_WITHDRAWN = "WITHDRAWN";

    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final AttendanceRepository attendanceRepository;
    private final MessageService messageService;
    private final AuditLogService auditLogService;
    private final EmployerNameService employerNameService;

    @Transactional
    public JobApplication apply(ApplicationRequest request) {
        requireStudent();
        Long studentId = UserContext.requireUserId();
        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new BusinessException("岗位不存在或已被删除"));
        if (!"PUBLISHED".equals(job.getStatus())) {
            throw new BusinessException("该岗位暂不可申请");
        }
        if (applicationRepository.existsByStudentIdAndJobId(studentId, job.getId())) {
            throw new BusinessException("你已申请过该岗位，请勿重复申请");
        }
        long hired = applicationRepository.countByJobIdAndStatus(job.getId(), STATUS_HIRED);
        int headcount = job.getHeadcount() == null ? 0 : job.getHeadcount();
        if (hired >= headcount) {
            throw new BusinessException("该岗位已招满");
        }
        JobApplication application = new JobApplication();
        application.setJobId(job.getId());
        application.setStudentId(studentId);
        application.setEmployerId(job.getEmployerId());
        application.setCoverLetter(request.getCoverLetter());
        application.setStatus(STATUS_PENDING);
        application.setCreatedAt(LocalDateTime.now());
        return applicationRepository.save(application);
    }

    public Map<String, Object> mine() {
        requireStudent();
        Long studentId = UserContext.requireUserId();
        List<JobApplication> list = applicationRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        for (JobApplication application : list) {
            jobRepository.findById(application.getJobId()).ifPresent(job -> {
                application.setJobTitle(job.getTitle());
                application.setEmployerName(employerNameService.resolve(job.getEmployerId()));
                application.setSalaryType(job.getSalaryType());
                application.setSalaryAmount(job.getSalaryAmount());
                application.setSalaryUnit(job.getSalaryUnit());
            });
        }
        return PageSupport.result(list);
    }

    public Map<String, Object> jobApplications(Long jobId) {
        requireEmployer();
        Long employerId = UserContext.requireUserId();
        Job job = jobRepository.findById(jobId).orElseThrow(() -> new BusinessException("岗位不存在或已被删除"));
        if (!job.getEmployerId().equals(employerId)) {
            throw new BusinessException("无权查看该岗位的申请");
        }
        List<JobApplication> list = applicationRepository.findByJobIdOrderByCreatedAtDesc(jobId);
        Map<String, Object> data = PageSupport.result(list);
        for (JobApplication application : list) {
            application.setJobTitle(job.getTitle());
            fillStudentInfo(application);
        }
        data.put("list", list);
        data.put("jobTitle", job.getTitle());
        data.put("headcount", job.getHeadcount());
        return data;
    }

    @Transactional
    public JobApplication approve(Long id) {
        JobApplication application = loadOwnedApplication(id);
        if (!STATUS_PENDING.equals(application.getStatus())) {
            throw new BusinessException("该申请已处理，不能重复操作");
        }
        application.setStatus(STATUS_APPROVED);
        if (application.getReply() == null) {
            application.setReply("简历初审通过，请等待录用通知");
        }
        application.setHandledAt(LocalDateTime.now());
        JobApplication saved = applicationRepository.save(application);
        auditLogService.record(saved.getJobId(), jobTitle(saved.getJobId()), "APPLICATION_APPROVE", "申请初审通过");
        return saved;
    }

    @Transactional
    public JobApplication reject(Long id, String reply) {
        JobApplication application = loadOwnedApplication(id);
        if (!STATUS_PENDING.equals(application.getStatus())) {
            throw new BusinessException("该申请已处理，不能重复操作");
        }
        application.setStatus(STATUS_REJECTED);
        application.setReply(reply == null || reply.isBlank() ? "很遗憾，本次申请未通过，感谢你的投递" : reply);
        application.setHandledAt(LocalDateTime.now());
        applicationRepository.save(application);
        String title = jobTitle(application.getJobId());
        auditLogService.record(application.getJobId(), title, "APPLICATION_REJECT",
                application.getReply());
        messageService.send(application.getStudentId(), UserContext.getUserId(), "申请结果通知",
                "你申请的岗位《" + title + "》未通过：" + application.getReply(), "APPLICATION");
        return application;
    }

    @Transactional
    public JobApplication hire(Long id) {
        JobApplication application = loadOwnedApplication(id);
        if (!STATUS_APPROVED.equals(application.getStatus())) {
            throw new BusinessException("仅初审通过的申请可以录用");
        }
        Job job = jobRepository.findById(application.getJobId())
                .orElseThrow(() -> new BusinessException("岗位不存在或已被删除"));
        long hired = applicationRepository.countByJobIdAndStatus(job.getId(), STATUS_HIRED);
        int headcount = job.getHeadcount() == null ? 0 : job.getHeadcount();
        if (hired >= headcount) {
            throw new BusinessException("该岗位已招满");
        }
        application.setStatus(STATUS_HIRED);
        application.setHandledAt(LocalDateTime.now());
        applicationRepository.save(application);
        if (hired + 1 >= headcount) {
            job.setStatus("CLOSED");
            jobRepository.save(job);
        }
        auditLogService.record(application.getJobId(), job.getTitle(), "APPLICATION_HIRE",
                "确认录用申请 #" + application.getId());
        messageService.send(application.getStudentId(), UserContext.getUserId(), "录用通知",
                "恭喜！你已被《" + job.getTitle() + "》录用，请按时打卡并完成工作。", "APPLICATION");
        return application;
    }

    @Transactional
    public JobApplication complete(Long id) {
        JobApplication application = loadOwnedApplication(id);
        if (!STATUS_HIRED.equals(application.getStatus())) {
            throw new BusinessException("仅已录用的申请可以结束用工");
        }
        ensureNoOpenAttendance(application.getId());
        application.setStatus(STATUS_COMPLETED);
        application.setReply("用工已结束");
        application.setHandledAt(LocalDateTime.now());
        applicationRepository.save(application);
        String title = jobTitle(application.getJobId());
        auditLogService.record(application.getJobId(), title, "APPLICATION_COMPLETE", "结束用工申请 #" + application.getId());
        messageService.send(application.getStudentId(), UserContext.getUserId(), "用工结束通知",
                "你在《" + title + "》的用工已结束，可对岗位及负责人进行评价。", "APPLICATION");
        return application;
    }

    @Transactional
    public JobApplication resign(Long id) {
        requireStudent();
        Long studentId = UserContext.requireUserId();
        JobApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("申请记录不存在"));
        if (!application.getStudentId().equals(studentId)) {
            throw new BusinessException("只能辞去自己的岗位");
        }
        if (!STATUS_HIRED.equals(application.getStatus())) {
            throw new BusinessException("仅已录用的申请可以辞职");
        }
        ensureNoOpenAttendance(application.getId());
        application.setStatus(STATUS_RESIGNED);
        application.setReply("学生已辞职");
        application.setHandledAt(LocalDateTime.now());
        applicationRepository.save(application);

        Job job = jobRepository.findById(application.getJobId()).orElse(null);
        if (job != null) {
            auditLogService.record(job.getId(), job.getTitle(), "APPLICATION_RESIGN", "学生辞职申请 #" + application.getId());
            messageService.send(job.getEmployerId(), studentId, "学生辞职通知",
                    "学生已辞去《" + job.getTitle() + "》岗位，请及时处理后续考勤与结算。", "APPLICATION");
        }
        return application;
    }

    @Transactional
    public JobApplication withdraw(Long id) {
        requireStudent();
        Long studentId = UserContext.requireUserId();
        JobApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("申请记录不存在"));
        if (!application.getStudentId().equals(studentId)) {
            throw new BusinessException("只能撤回自己的申请");
        }
        if (!STATUS_PENDING.equals(application.getStatus()) && !STATUS_APPROVED.equals(application.getStatus())) {
            throw new BusinessException("该申请当前状态不可撤回");
        }
        application.setStatus(STATUS_WITHDRAWN);
        application.setHandledAt(LocalDateTime.now());
        JobApplication saved = applicationRepository.save(application);
        auditLogService.record(saved.getJobId(), jobTitle(saved.getJobId()), "APPLICATION_WITHDRAW", "学生撤回申请");
        return saved;
    }

    private void ensureNoOpenAttendance(Long applicationId) {
        boolean hasOpen = attendanceRepository.findByApplicationId(applicationId).stream()
                .anyMatch(a -> a.getCheckOutTime() == null);
        if (hasOpen) {
            throw new BusinessException("请先完成签退再操作");
        }
    }

    private JobApplication loadOwnedApplication(Long id) {
        requireEmployer();
        Long employerId = UserContext.requireUserId();
        JobApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("申请记录不存在"));
        if (!application.getEmployerId().equals(employerId)) {
            throw new BusinessException("无权处理该申请");
        }
        return application;
    }

    private void fillStudentInfo(JobApplication application) {
        User student = userRepository.findById(application.getStudentId()).orElse(null);
        if (student == null) {
            return;
        }
        application.setStudentName(student.getRealName());
        application.setPhone(student.getPhone());
        application.setCreditScore(student.getCreditScore());
        StudentProfile profile = studentProfileRepository.findByUserId(student.getId()).orElse(null);
        if (profile != null) {
            application.setStudentNo(profile.getStudentNo());
            application.setMajor(profile.getMajor());
            application.setGrade(profile.getGrade());
            application.setCollege(profile.getCollege());
            application.setSkills(profile.getSkills());
            application.setBio(profile.getBio());
            application.setVerified(profile.getVerified());
        }
    }

    private String jobTitle(Long jobId) {
        return jobRepository.findById(jobId).map(Job::getTitle).orElse("岗位");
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
