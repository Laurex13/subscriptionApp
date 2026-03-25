package com.subscription.subscriptionapi.repository;



import com.subscription.subscriptionapi.entity.Plan;
import com.subscription.subscriptionapi.enums.ServiceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlanRepository extends JpaRepository<Plan, Long> {

    List<Plan> findByActiveTrue();

    List<Plan> findByActiveTrueAndServiceType(ServiceType serviceType);

    List<Plan> findByOperatorId(Long operatorId);
}