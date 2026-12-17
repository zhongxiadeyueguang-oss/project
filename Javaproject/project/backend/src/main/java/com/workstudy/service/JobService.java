package com.workstudy.service;

import com.workstudy.common.BusinessException;
import com.workstudy.common.DtoUtil;
import com.workstudy.common.PageSupport;
import com.workstudy.dto.JobRequest;
import com.workstudy.entity.Job;
import com.workstudy.repository.EmployerProfileRepository;
import com.workstudy.repository.JobApplicationRepository;
import com.workstudy.repository.JobRepository;
import com.workstudy.repository.UserRepository;
import com.workstudy.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobService {

    private static final Pattern NUMBER_PATTERN = Pattern.compile("(\\d+(?:\\.\\d+)?)");

    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;
    private final EmployerProfileRepository employerProfileRepository;
    private final UserRepository userRepository;
    private final EmployerNameService employerNameService;

    public Map<String, Object> list(String keyword, String category, String salaryType, String sort, int page, int size) {
        List<Job> jobs = new ArrayList<>(jobRepository.search("PUBLISHED", DtoUtil.nz(keyword), DtoUtil.nz(category), DtoUtil.nz(salaryType)));
        String order = DtoUtil.nz(sort);
        if ("salary".equals(order)) {
            jobs.sort(Comparator.comparing((Job j) -> j.getSalaryAmount() == null ? BigDecimal.ZERO : j.getSalaryAmount()).reversed());
        } else if ("hours".equals(order)) {
            jobs.sort(Comparator.comparingInt(this::parseHours));
        } else {
            jobs.sort(Comparator.comparing(Job::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        }
        int pageNo = Math.max(page, 1);
        int pageSize = Math.max(size, 1);
        int from = Math.min((pageNo - 1) * pageSize, jobs.size());
        int to = Math.min(from + pageSize, jobs.size());
        List<Job> slice = from >= jobs.size() ? new ArrayList<>() : new ArrayList<>(jobs.subList(from, to));
        slice.forEach(this::enrichForList);
        return PageSupport.result(jobs.size(), slice);
    }

    public Map<String, Object> stats() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("publishedCount", jobRepository.countByStatus("PUBLISHED"));
        data.put("hiredCount", applicationRepository.countByStatus("HIRED"));
        data.put("studentCount", userRepository.countByRole("STUDENT"));
        return data;
    }

    public List<Map<String, Object>> categories() {
        List<Job> published = jobRepository.findByStatusOrderByCreatedAtDesc("PUBLISHED");
        Map<String, Long> counts = published.stream()
                .collect(Collectors.groupingBy(j -> j.getCategory() == null ? "其他" : j.getCategory(), LinkedHashMap::new, Collectors.counting()));
        List<Map<String, Object>> list = new ArrayList<>();
        Map<String, Object> all = new LinkedHashMap<>();
        all.put("name", "全部");
        all.put("count", published.size());
        list.add(all);
        counts.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .forEach(e -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("name", e.getKey());
                    item.put("count", e.getValue());
                    list.add(item);
                });
        return list;
    }

    public Job detail(Long id) {
        Job job = jobRepository.findById(id).orElseThrow(() -> new BusinessException("岗位不存在或已被删除"));
        String role = UserContext.getRole();
        Long userId = UserContext.getUserId();
        boolean owner = "EMPLOYER".equals(role) && job.getEmployerId().equals(userId);
        boolean admin = "ADMIN".equals(role);
        if (!"PUBLISHED".equals(job.getStatus()) && !owner && !admin) {
            throw new BusinessException("该岗位暂不可查看");
        }
        enrichForDetail(job);
        return job;
    }

    @Transactional
    public Job publish(JobRequest request) {
        requireEmployer();
        Long userId = UserContext.requireUserId();
        Job job = new Job();
        job.setEmployerId(userId);
        applyRequest(job, request);
        job.setStatus("PENDING");
        job.setCreatedAt(LocalDateTime.now());
        return jobRepository.save(job);
    }

    @Transactional
    public Job update(Long id, JobRequest request) {
        requireEmployer();
        Long userId = UserContext.requireUserId();
        Job job = jobRepository.findById(id).orElseThrow(() -> new BusinessException("岗位不存在或已被删除"));
        if (!job.getEmployerId().equals(userId)) {
            throw new BusinessException("只能修改自己发布的岗位");
        }
        if ("CLOSED".equals(job.getStatus())) {
            throw new BusinessException("已关闭的岗位不能修改");
        }
        applyRequest(job, request);
        job.setStatus("PENDING");
        job.setAuditTime(null);
        job.setRejectReason(null);
        return jobRepository.save(job);
    }

    private void applyRequest(Job job, JobRequest request) {
        String salaryType = DtoUtil.nz(request.getSalaryType());
        if (salaryType.isEmpty()) {
            salaryType = "HOURLY";
        }
        if (!"HOURLY".equals(salaryType) && !"DAILY".equals(salaryType) && !"MONTHLY".equals(salaryType)) {
            throw new BusinessException("计薪方式不正确，应为 HOURLY / DAILY / MONTHLY");
        }
        if (request.getHeadcount() == null || request.getHeadcount() <= 0) {
            throw new BusinessException("招聘人数必须大于 0");
        }
        job.setTitle(request.getTitle().trim());
        job.setCategory(request.getCategory() == null ? "其他" : request.getCategory());
        job.setSalaryType(salaryType);
        job.setSalaryAmount(request.getSalaryAmount());
        job.setSalaryUnit(request.getSalaryUnit() == null ? defaultUnit(salaryType) : request.getSalaryUnit());
        job.setWorkTime(request.getWorkTime());
        job.setLocation(request.getLocation());
        job.setHeadcount(request.getHeadcount());
        job.setDescription(request.getDescription());
        job.setRequirements(request.getRequirements());
        job.setUrgent(request.getUrgent() != null && request.getUrgent());
    }

    public Map<String, Object> mine() {
        requireEmployer();
        Long userId = UserContext.requireUserId();
        List<Job> jobs = jobRepository.findByEmployerIdOrderByCreatedAtDesc(userId);
        for (Job job : jobs) {
            employerNameService.fill(job);
            long applications = applicationRepository.countByJobId(job.getId());
            long hired = applicationRepository.countByJobIdAndStatus(job.getId(), "HIRED");
            job.setApplicationCount((int) applications);
            job.setHiredCount((int) hired);
            job.setRemaining(Math.max((job.getHeadcount() == null ? 0 : job.getHeadcount()) - (int) hired, 0));
        }
        return PageSupport.result(jobs);
    }

    @Transactional
    public void close(Long id) {
        requireEmployer();
        Long userId = UserContext.requireUserId();
        Job job = jobRepository.findById(id).orElseThrow(() -> new BusinessException("岗位不存在或已被删除"));
        if (!job.getEmployerId().equals(userId)) {
            throw new BusinessException("只能关闭自己发布的岗位");
        }
        if ("CLOSED".equals(job.getStatus())) {
            throw new BusinessException("该岗位已关闭");
        }
        job.setStatus("CLOSED");
        jobRepository.save(job);
    }

    private void enrichForList(Job job) {
        employerNameService.fill(job);
        long hired = applicationRepository.countByJobIdAndStatus(job.getId(), "HIRED");
        job.setHiredCount((int) hired);
        job.setRemaining(Math.max((job.getHeadcount() == null ? 0 : job.getHeadcount()) - (int) hired, 0));
        boolean applied = "STUDENT".equals(UserContext.getRole())
                && UserContext.getUserId() != null
                && applicationRepository.existsByStudentIdAndJobId(UserContext.getUserId(), job.getId());
        job.setApplied(applied);
    }

    private void enrichForDetail(Job job) {
        enrichForList(job);
        employerProfileRepository.findByUserId(job.getEmployerId())
                .ifPresent(p -> job.setEmployerDescription(p.getDescription()));
    }

    private int parseHours(Job job) {
        String text = job.getWorkTime();
        if (text == null) {
            return Integer.MAX_VALUE;
        }
        Matcher matcher = NUMBER_PATTERN.matcher(text);
        if (matcher.find()) {
            try {
                return (int) Double.parseDouble(matcher.group(1));
            } catch (NumberFormatException ignored) {
                return Integer.MAX_VALUE;
            }
        }
        return Integer.MAX_VALUE;
    }

    private String defaultUnit(String salaryType) {
        return switch (salaryType) {
            case "DAILY" -> "天";
            case "MONTHLY" -> "月";
            default -> "小时";
        };
    }

    private void requireEmployer() {
        if (!"EMPLOYER".equals(UserContext.requireRole())) {
            throw new BusinessException("仅岗位负责人账号可以执行该操作");
        }
    }
}
