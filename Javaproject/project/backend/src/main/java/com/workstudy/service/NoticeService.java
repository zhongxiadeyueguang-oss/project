package com.workstudy.service;

import com.workstudy.common.BusinessException;
import com.workstudy.common.DtoUtil;
import com.workstudy.common.PageSupport;
import com.workstudy.dto.NoticeRequest;
import com.workstudy.entity.Notice;
import com.workstudy.entity.User;
import com.workstudy.repository.NoticeRepository;
import com.workstudy.repository.UserRepository;
import com.workstudy.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NoticeService {

    private final NoticeRepository noticeRepository;
    private final UserRepository userRepository;
    private final MessageService messageService;
    private final AuditLogService auditLogService;

    public Map<String, Object> list(int page, int size) {
        Page<Notice> result = noticeRepository.findAll(
                PageRequest.of(Math.max(page - 1, 0), Math.max(size, 1), Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageSupport.result(result.getTotalElements(), result.getContent());
    }

    public Notice detail(Long id) {
        return noticeRepository.findById(id)
                .orElseThrow(() -> new BusinessException("公告不存在或已被删除"));
    }

    @Transactional
    public Notice publish(NoticeRequest request) {
        Long adminId = UserContext.requireUserId();
        if (!"ADMIN".equals(UserContext.requireRole())) {
            throw new BusinessException("仅管理员可以发布公告");
        }
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new BusinessException("用户不存在或已被删除"));
        Notice notice = new Notice();
        notice.setTitle(request.getTitle().trim());
        notice.setContent(request.getContent());
        notice.setPublisherId(adminId);
        notice.setPublisherName(admin.getRealName());
        notice.setType(DtoUtil.nz(request.getType()).isEmpty() ? "ANNOUNCEMENT" : request.getType());
        notice.setCreatedAt(LocalDateTime.now());
        notice = noticeRepository.save(notice);
        auditLogService.record(null, notice.getTitle(), "NOTICE_PUBLISH", "发布公告：" + notice.getTitle());

        for (User user : userRepository.findAll()) {
            messageService.send(user.getId(), adminId, "公告：" + notice.getTitle(),
                    notice.getContent(), "SYSTEM");
        }
        return notice;
    }
}
