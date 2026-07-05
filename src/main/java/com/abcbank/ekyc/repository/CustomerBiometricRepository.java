package com.abcbank.ekyc.repository;

import com.abcbank.ekyc.entity.CustomerBiometric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerBiometricRepository extends JpaRepository<CustomerBiometric, Long> {
}
