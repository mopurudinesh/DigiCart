package com.digicart.auth.repository;

import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.digicart.auth.model.UserAccount;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    org.springframework.data.domain.Page<UserAccount> findAllByOrderByCreatedAtDescIdDesc(org.springframework.data.domain.Pageable pageable);
    @Query("select user from UserAccount user where user.role = :role and "
            + "(:search = '' or lower(user.email) like lower(concat('%',:search,'%')) "
            + "or lower(user.firstName) like lower(concat('%',:search,'%')) "
            + "or lower(user.lastName) like lower(concat('%',:search,'%')) "
            + "or cast(user.id as string) like concat('%',:search,'%'))")
    org.springframework.data.domain.Page<UserAccount> searchByRole(@Param("role") com.digicart.auth.model.UserRole role,
            @Param("search") String search,org.springframework.data.domain.Pageable pageable);
    long countByRoleAndEnabledTrue(com.digicart.auth.model.UserRole role);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select user from UserAccount user where user.id = :id")
    Optional<UserAccount> findByIdForCartUpdate(@Param("id") long id);
}
