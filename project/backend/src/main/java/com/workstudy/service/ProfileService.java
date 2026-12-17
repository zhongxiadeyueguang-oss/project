package com.workstudy.service;

import com.workstudy.common.BusinessException;
import com.workstudy.common.DtoUtil;
import com.workstudy.common.PasswordUtil;
import com.workstudy.dto.PasswordRequest;
import com.workstudy.dto.ProfileUpdateRequest;
import com.workstudy.dto.VerifyRequest;
import com.workstudy.entity.EmployerProfile;
import com.workstudy.entity.StudentProfile;
import com.workstudy.entity.User;
import com.workstudy.repository.EmployerProfileRepository;
import com.workstudy.repository.StudentProfileRepository;
import com.workstudy.repository.UserRepository;
import com.workstudy.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final EmployerProfileRepository employerProfileRepository;

    public Map<String, Object> get() {
        Long userId = UserContext.requireUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在或已被删除"));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", DtoUtil.userMap(user));
        Object profile = null;
        if ("STUDENT".equals(user.getRole())) {
            profile = studentProfileRepository.findByUserId(userId).orElse(null);
            data.put("studentProfile", profile);
        } else if ("EMPLOYER".equals(user.getRole())) {
            profile = employerProfileRepository.findByUserId(userId).orElse(null);
            data.put("employerProfile", profile);
        }
        data.put("profile", profile);
        return data;
    }

    @Transactional
    public Map<String, Object> update(ProfileUpdateRequest request) {
        Long userId = UserContext.requireUserId();
        String role = UserContext.requireRole();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在或已被删除"));

        if (!blank(request.getRealName())) {
            user.setRealName(request.getRealName().trim());
        }
        if (!blank(request.getPhone())) {
            String phone = request.getPhone().trim();
            if (!phone.equals(user.getPhone()) && userRepository.existsByPhoneAndIdNot(phone, userId)) {
                throw new BusinessException("手机号已被使用");
            }
            user.setPhone(phone);
        }
        userRepository.save(user);

        if ("STUDENT".equals(role)) {
            StudentProfile profile = studentProfileRepository.findByUserId(userId)
                    .orElseGet(() -> {
                        StudentProfile created = new StudentProfile();
                        created.setUserId(userId);
                        created.setVerified(false);
                        return created;
                    });
            if (!blank(request.getMajor())) {
                profile.setMajor(request.getMajor().trim());
            }
            if (!blank(request.getGrade())) {
                profile.setGrade(request.getGrade().trim());
            }
            if (!blank(request.getCollege())) {
                profile.setCollege(request.getCollege().trim());
            }
            if (!blank(request.getSkills())) {
                profile.setSkills(request.getSkills().trim());
            }
            if (!blank(request.getBio())) {
                profile.setBio(request.getBio().trim());
            }
            studentProfileRepository.save(profile);
        } else if ("EMPLOYER".equals(role)) {
            EmployerProfile profile = employerProfileRepository.findByUserId(userId)
                    .orElseGet(() -> {
                        EmployerProfile created = new EmployerProfile();
                        created.setUserId(userId);
                        created.setVerified(false);
                        return created;
                    });
            if (!blank(request.getCompanyName())) {
                profile.setCompanyName(request.getCompanyName().trim());
            }
            if (!blank(request.getContact())) {
                profile.setContact(request.getContact().trim());
            }
            if (!blank(request.getPhone())) {
                String phone = request.getPhone().trim();
                if (!phone.equals(user.getPhone()) && userRepository.existsByPhoneAndIdNot(phone, userId)) {
                    throw new BusinessException("手机号已被使用");
                }
                profile.setPhone(phone);
            }
            if (!blank(request.getAddress())) {
                profile.setAddress(request.getAddress().trim());
            }
            if (!blank(request.getDescription())) {
                profile.setDescription(request.getDescription().trim());
            }
            employerProfileRepository.save(profile);
        } else {
            throw new BusinessException("当前账号无需维护个人资料");
        }
        return get();
    }

    @Transactional
    public Map<String, Object> verify(VerifyRequest request) {
        Long userId = UserContext.requireUserId();
        if (!"STUDENT".equals(UserContext.requireRole())) {
            throw new BusinessException("仅学生账号可以进行实名认证");
        }
        StudentProfile profile = studentProfileRepository.findByUserId(userId)
                .orElseGet(() -> {
                    StudentProfile created = new StudentProfile();
                    created.setUserId(userId);
                    return created;
                });
        String studentNo = request.getStudentNo().trim();
        if (studentProfileRepository.existsByStudentNoAndUserIdNot(studentNo, userId)) {
            throw new BusinessException("学号已被绑定");
        }
        String idCardMasked = maskIdCard(request.getIdCard().trim());
        if (studentProfileRepository.existsByIdCardMaskedAndUserIdNot(idCardMasked, userId)) {
            throw new BusinessException("身份证号已被绑定");
        }
        profile.setStudentNo(studentNo);
        profile.setIdCardMasked(idCardMasked);
        profile.setVerified(true);
        studentProfileRepository.save(profile);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("verified", true);
        data.put("studentNo", profile.getStudentNo());
        data.put("idCardMasked", profile.getIdCardMasked());
        data.put("profile", profile);
        return data;
    }

    @Transactional
    public Map<String, Object> changePassword(PasswordRequest request) {
        Long userId = UserContext.requireUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在或已被删除"));
        if (!PasswordUtil.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        if (request.getNewPassword().trim().length() < 6) {
            throw new BusinessException("新密码长度至少 6 位");
        }
        if (PasswordUtil.matches(request.getNewPassword(), user.getPassword())) {
            throw new BusinessException("新密码不能与原密码相同");
        }
        user.setPassword(PasswordUtil.encode(request.getNewPassword().trim()));
        userRepository.save(user);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("updated", true);
        return data;
    }

    private String maskIdCard(String idCard) {
        if (idCard.length() <= 8) {
            return "****";
        }
        return idCard.substring(0, 4) + "********" + idCard.substring(idCard.length() - 4);
    }

    private boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
