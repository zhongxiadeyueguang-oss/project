package com.workstudy.repository;

import com.workstudy.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    long countByRole(String role);

    List<User> findAll();

    @Query("select u from User u where " +
            "(:role = '' or u.role = :role) and " +
            "(:status = -1 or u.status = :status) and " +
            "(:college = '' or exists (select p.id from StudentProfile p " +
            " where p.userId = u.id and p.college like concat('%', :college, '%'))) and " +
            "(:keyword = '' or u.username like concat('%', :keyword, '%') " +
            " or u.realName like concat('%', :keyword, '%') " +
            " or u.phone like concat('%', :keyword, '%') " +
            " or exists (select sp.id from StudentProfile sp " +
            " where sp.userId = u.id and sp.studentNo like concat('%', :keyword, '%')))")
    Page<User> search(@Param("role") String role, @Param("keyword") String keyword,
                      @Param("college") String college, @Param("status") int status, Pageable pageable);
}
