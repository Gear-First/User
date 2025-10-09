package com.gearfirst.user.api.auth.repository;

import com.gearfirst.user.api.auth.entity.UserBlacklist;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserBlacklistRepository extends JpaRepository<UserBlacklist, Long> {

    @Query("select ub from UserBlacklist ub where ub.email = :email and ub.revokedAt is null and (ub.expiresAt is null or ub.expiresAt > :now)")
    Optional<UserBlacklist> findActiveByEmail(@Param("email") String email, @Param("now") Instant now);

    @Query("select ub from UserBlacklist ub where ub.user.id = :userId and ub.revokedAt is null and (ub.expiresAt is null or ub.expiresAt > :now)")
    Optional<UserBlacklist> findActiveByUserId(@Param("userId") Long userId, @Param("now") Instant now);

    boolean existsByToken(String token);
}
