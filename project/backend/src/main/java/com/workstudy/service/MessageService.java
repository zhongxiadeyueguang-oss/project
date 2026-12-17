package com.workstudy.service;

import com.workstudy.common.BusinessException;
import com.workstudy.common.PageSupport;
import com.workstudy.entity.Message;
import com.workstudy.repository.MessageRepository;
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
public class MessageService {

    private final MessageRepository messageRepository;

    @Transactional
    public void send(Long receiverId, Long senderId, String title, String content, String type) {
        if (receiverId == null) {
            return;
        }
        Message message = new Message();
        message.setReceiverId(receiverId);
        message.setSenderId(senderId);
        message.setTitle(title);
        if (content != null && content.length() > 2000) {
            content = content.substring(0, 2000);
        }
        message.setContent(content);
        message.setType(type == null ? "SYSTEM" : type);
        message.setReadFlag(false);
        message.setCreatedAt(LocalDateTime.now());
        messageRepository.save(message);
    }

    public Map<String, Object> list() {
        Long userId = UserContext.requireUserId();
        List<Message> list = messageRepository.findByReceiverIdOrderByCreatedAtDesc(userId);
        Map<String, Object> data = PageSupport.result(list);
        data.put("unreadCount", messageRepository.countByReceiverIdAndReadFlagFalse(userId));
        return data;
    }

    @Transactional
    public void read(Long id) {
        Long userId = UserContext.requireUserId();
        Message message = messageRepository.findById(id).orElseThrow(() -> new BusinessException("消息不存在"));
        if (!message.getReceiverId().equals(userId)) {
            throw new BusinessException("无权操作该消息");
        }
        message.setReadFlag(true);
        messageRepository.save(message);
    }

    @Transactional
    public Map<String, Object> readAll() {
        Long userId = UserContext.requireUserId();
        List<Message> list = messageRepository.findByReceiverId(userId);
        int updated = 0;
        for (Message message : list) {
            if (!Boolean.TRUE.equals(message.getReadFlag())) {
                message.setReadFlag(true);
                updated++;
            }
        }
        if (updated > 0) {
            messageRepository.saveAll(list);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("updated", updated);
        return data;
    }
}
