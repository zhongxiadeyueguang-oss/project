package com.workstudy.service;

import com.workstudy.entity.EmployerProfile;
import com.workstudy.entity.Job;
import com.workstudy.entity.User;
import com.workstudy.repository.EmployerProfileRepository;
import com.workstudy.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployerNameService {

    private final EmployerProfileRepository employerProfileRepository;
    private final UserRepository userRepository;

    public String resolve(Long employerId) {
        if (employerId == null) {
            return null;
        }
        EmployerProfile profile = employerProfileRepository.findByUserId(employerId).orElse(null);
        if (profile != null && profile.getCompanyName() != null && !profile.getCompanyName().isBlank()) {
            return profile.getCompanyName();
        }
        return userRepository.findById(employerId)
                .map(User::getRealName)
                .orElse("校园用人单位");
    }

    public void fill(Job job) {
        if (job != null) {
            job.setEmployerName(resolve(job.getEmployerId()));
        }
    }
}
