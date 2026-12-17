package com.workstudy.service;

import com.workstudy.common.BusinessException;
import com.workstudy.common.DtoUtil;
import com.workstudy.common.PasswordUtil;
import com.workstudy.dto.LoginRequest;
import com.workstudy.dto.RegisterEmployerRequest;
import com.workstudy.dto.RegisterStudentRequest;
import com.workstudy.entity.EmployerProfile;
import com.workstudy.entity.StudentProfile;
import com.workstudy.entity.User;
import com.workstudy.repository.EmployerProfileRepository;
import com.workstudy.repository.StudentProfileRepository;
import com.workstudy.repository.UserRepository;
import com.workstudy.security.JwtUtil;
import com.workstudy.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final EmployerProfileRepository employerProfileRepository;
    private final JwtUtil jwtUtil;

    public Map<String, Object> login(LoginRequest request) {
        String username = DtoUtil.nz(request.getUsername());
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户名或密码错误"));
        if (!PasswordUtil.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }
        return buildAuthResult(user);
    }

    @Transactional
    public Map<String, Object> registerStudent(RegisterStudentRequest request) {
        String username = DtoUtil.nz(request.getUsername());
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException("用户名已被注册");
        }
        String phone = DtoUtil.nz(request.getPhone());
        if (!phone.isEmpty() && userRepository.existsByPhone(phone)) {
            throw new BusinessException("手机号已被注册");
        }
        String studentNo = DtoUtil.nz(request.getStudentNo());
        if (!studentNo.isEmpty() && studentProfileRepository.existsByStudentNo(studentNo)) {
            throw new BusinessException("学号已被注册");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(PasswordUtil.encode(request.getPassword()));
        user.setRole("STUDENT");
        user.setRealName(request.getRealName());
        user.setPhone(phone.isEmpty() ? null : phone);
        user.setStatus(1);
        user.setCreditScore(100);
        user.setCreatedAt(LocalDateTime.now());
        user = userRepository.save(user);

        StudentProfile profile = new StudentProfile();
        profile.setUserId(user.getId());
        profile.setStudentNo(studentNo.isEmpty() ? null : studentNo);
        profile.setMajor(request.getMajor());
        profile.setGrade(request.getGrade());
        profile.setCollege(request.getCollege());
        profile.setVerified(false);
        studentProfileRepository.save(profile);

        return buildAuthResult(user);
    }

    @Transactional
    public Map<String, Object> registerEmployer(RegisterEmployerRequest request) {
        String username = DtoUtil.nz(request.getUsername());
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException("用户名已被注册");
        }
        String phone = DtoUtil.nz(request.getPhone());
        if (!phone.isEmpty() && userRepository.existsByPhone(phone)) {
            throw new BusinessException("手机号已被注册");
        }
        String licenseNo = DtoUtil.nz(request.getLicenseNo());
        if (!licenseNo.isEmpty() && employerProfileRepository.existsByLicenseNo(licenseNo)) {
            throw new BusinessException("营业执照号已被注册");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(PasswordUtil.encode(request.getPassword()));
        user.setRole("EMPLOYER");
        user.setRealName(request.getRealName());
        user.setPhone(phone.isEmpty() ? null : phone);
        user.setStatus(1);
        user.setCreditScore(100);
        user.setCreatedAt(LocalDateTime.now());
        user = userRepository.save(user);

        EmployerProfile profile = new EmployerProfile();
        profile.setUserId(user.getId());
        profile.setCompanyName(request.getCompanyName());
        profile.setContact(request.getContact() == null ? request.getRealName() : request.getContact());
        profile.setPhone(phone.isEmpty() ? null : phone);
        profile.setAddress(request.getAddress());
        profile.setLicenseNo(licenseNo.isEmpty() ? null : licenseNo);
        profile.setDescription(request.getDescription());
        profile.setVerified(false);
        employerProfileRepository.save(profile);

        return buildAuthResult(user);
    }

    public Map<String, Object> me() {
        Long userId = UserContext.requireUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在或已被删除"));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", DtoUtil.userMap(user));
        Object profile;
        if ("STUDENT".equals(user.getRole())) {
            profile = studentProfileRepository.findByUserId(userId).orElse(null);
        } else if ("EMPLOYER".equals(user.getRole())) {
            profile = employerProfileRepository.findByUserId(userId).orElse(null);
        } else {
            profile = null;
        }
        data.put("profile", profile);
        return data;
    }

    public Map<String, Object> buildAuthResult(User user) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", jwtUtil.generate(user.getId(), user.getRole()));
        data.put("user", DtoUtil.userMap(user));
        return data;
    }
}
