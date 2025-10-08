package com.gearfirst.user.api.auth.repository;

import com.gearfirst.user.api.auth.entity.WhitelistInvite;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WhitelistInviteRepository extends JpaRepository<WhitelistInvite, Long> {
    Optional<WhitelistInvite> findByToken(String token);
}
