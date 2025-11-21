package com.faisal.repository;

import com.faisal.model.VerificationCode;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VerificationCodeRepository extends JpaRepository<VerificationCode, Long> {
  VerificationCode findByEmail(String email);
    void deleteByEmail(String email);

}
