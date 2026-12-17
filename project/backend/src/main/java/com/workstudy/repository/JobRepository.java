package com.workstudy.repository;

import com.workstudy.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByStatusOrderByCreatedAtDesc(String status);

    List<Job> findByStatusInOrderByCreatedAtDesc(List<String> statuses);

    long countByStatus(String status);

    List<Job> findByEmployerIdOrderByCreatedAtDesc(Long employerId);

    @Query("select j from Job j where j.status = :status and " +
            "(:keyword = '' or j.title like concat('%', :keyword, '%') " +
            " or j.employerId in (select u.id from User u where u.realName like concat('%', :keyword, '%')) " +
            " or j.employerId in (select p.userId from EmployerProfile p where p.companyName like concat('%', :keyword, '%'))) and " +
            "(:category = '' or j.category = :category) and " +
            "(:salaryType = '' or j.salaryType = :salaryType)")
    List<Job> search(@Param("status") String status,
                     @Param("keyword") String keyword,
                     @Param("category") String category,
                     @Param("salaryType") String salaryType);

    @Query("select j from Job j where " +
            "(:status = '' or j.status = :status) and " +
            "(:keyword = '' or j.title like concat('%', :keyword, '%') " +
            " or j.employerId in (select u.id from User u where u.realName like concat('%', :keyword, '%')) " +
            " or j.employerId in (select p.userId from EmployerProfile p where p.companyName like concat('%', :keyword, '%')))")
    Page<Job> adminSearch(@Param("status") String status, @Param("keyword") String keyword, Pageable pageable);

    long countByEmployerId(Long employerId);
}
