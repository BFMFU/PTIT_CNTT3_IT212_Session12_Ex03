package com.abcbank.ekyc.repository;

import com.abcbank.ekyc.entity.EkycSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EkycSessionRepository extends JpaRepository<EkycSession, Long> {
    Optional<EkycSession> findBySessionToken(String sessionToken);
    Optional<EkycSession> findByPhoneNumber(String phoneNumber);
}
