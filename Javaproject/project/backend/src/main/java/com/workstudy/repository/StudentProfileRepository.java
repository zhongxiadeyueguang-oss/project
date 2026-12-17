package com.workstudy.repository;

import com.workstudy.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {

    Optional<StudentProfile> findByUserId(Long userId);

    boolean existsByStudentNo(String studentNo);

    boolean existsByStudentNoAndUserIdNot(String studentNo, Long userId);

    boolean existsByIdCardMasked(String idCardMasked);

    boolean existsByIdCardMaskedAndUserIdNot(String idCardMasked, Long userId);
}
