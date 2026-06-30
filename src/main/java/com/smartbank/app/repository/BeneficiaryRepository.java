package com.smartbank.app.repository;

import com.smartbank.app.model.Beneficiary;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {
    List<Beneficiary> findAllByOrderByIdDesc();
    List<Beneficiary> findByOwnerAccountIdOrderByIdDesc(Long ownerAccountId);
}
