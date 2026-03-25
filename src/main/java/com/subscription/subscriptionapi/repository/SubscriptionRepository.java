package com.subscription.subscriptionapi.repository;

import com.subscription.subscriptionapi.entity.Subscription;
import com.subscription.subscriptionapi.enums.ServiceType;
import com.subscription.subscriptionapi.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByCustomerId(Long customerId);

    Optional<Subscription> findByCustomerIdAndServiceTypeAndStatus(
            Long customerId,
            ServiceType serviceType,
            SubscriptionStatus status
    );
}