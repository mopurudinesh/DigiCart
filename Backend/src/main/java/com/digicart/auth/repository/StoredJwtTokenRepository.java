package com.digicart.auth.repository;

import java.util.Optional;
import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import com.digicart.auth.model.StoredJwtToken;

public interface StoredJwtTokenRepository extends JpaRepository<StoredJwtToken, Long> {
    @Query("select token from StoredJwtToken token join fetch token.user where token.jwtId = :jwtId")
    Optional<StoredJwtToken> findByJwtId(@Param("jwtId") String jwtId);

    @Modifying
    @Query("update StoredJwtToken token set token.revokedAt = CURRENT_TIMESTAMP where token.jwtId = :jwtId and token.revokedAt is null")
    int revokeByJwtId(@Param("jwtId") String jwtId);

    @Modifying
    @Query("update StoredJwtToken token set token.revokedAt = :revokedAt where token.user.id = :userId and token.revokedAt is null")
    int revokeAllByUserId(@Param("userId") long userId, @Param("revokedAt") LocalDateTime revokedAt);
}
