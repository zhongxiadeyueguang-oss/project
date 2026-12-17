package com.workstudy.repository;

import com.workstudy.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByReceiverIdOrderByCreatedAtDesc(Long receiverId);

    long countByReceiverIdAndReadFlagFalse(Long receiverId);

    List<Message> findByReceiverId(Long receiverId);
}
