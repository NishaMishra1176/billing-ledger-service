package com.incomeprotection.billing_ledger_service.repository;

import com.incomeprotection.billing_ledger_service.entity.PremiumPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PremiumPlanRepository extends JpaRepository<PremiumPlan, Long> {

    Optional<PremiumPlan> findByPlanCode(String planCode);

    boolean existsByPlanCode(String planCode);

    List<PremiumPlan> findByActiveTrue();
}
