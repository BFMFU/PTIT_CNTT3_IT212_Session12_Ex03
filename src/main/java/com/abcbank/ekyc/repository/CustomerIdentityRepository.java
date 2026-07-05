package com.abcbank.ekyc.repository;

import com.abcbank.ekyc.entity.CustomerIdentity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerIdentityRepository extends JpaRepository<CustomerIdentity, Long> {
    boolean existsByCitizenId(String citizenId);
}
