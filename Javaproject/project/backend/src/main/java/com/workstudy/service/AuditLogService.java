package com.workstudy.service;

import com.workstudy.entity.AuditLog;
import com.workstudy.entity.User;
import com.workstudy.repository.AuditLogRepository;
import com.workstudy.repository.UserRepository;
import com.workstudy.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public void record(Long jobId, String objectTitle, String action, String reason) {
        Long operatorId = UserContext.getUserId();
        User operator = operatorId == null ? null : userRepository.findById(operatorId).orElse(null);
        record(jobId, objectTitle, action, reason, operatorId, operator == null ? null : operator.getRealName());
    }

    public void record(Long jobId, String objectTitle, String action, String reason, Long operatorId, String operatorName) {
        AuditLog log = new AuditLog();
        log.setJobId(jobId);
        log.setObjectTitle(truncate(objectTitle, 120));
        log.setOperatorId(operatorId);
        log.setOperatorName(truncate(operatorName, 50));
        log.setAction(truncate(action, 20));
        log.setReason(truncate(reason, 255));
        log.setCreatedAt(LocalDateTime.now());
        auditLogRepository.save(log);
    }

    private String truncate(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() <= max ? value : value.substring(0, max);
    }
}
