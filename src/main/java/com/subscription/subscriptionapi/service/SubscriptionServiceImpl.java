package com.subscription.subscriptionapi.service;


import com.subscription.subscriptionapi.entity.Customer;
import com.subscription.subscriptionapi.entity.Plan;
import com.subscription.subscriptionapi.entity.Subscription;
import com.subscription.subscriptionapi.enums.SubscriptionStatus;
import com.subscription.subscriptionapi.exception.BusinessException;
import com.subscription.subscriptionapi.exception.ResourceNotFoundException;
import com.subscription.subscriptionapi.repository.CustomerRepository;
import com.subscription.subscriptionapi.repository.PlanRepository;
import com.subscription.subscriptionapi.repository.SubscriptionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final CustomerRepository customerRepository;
    private final PlanRepository planRepository;

    @Override
    @Transactional
    public Subscription subscribe(Long customerId, Long planId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found"));

        if (!plan.isActive()) {
            throw new BusinessException("Cannot subscribe to inactive plan");
        }

        // 🔥 RULE: One active subscription per service type
        subscriptionRepository
                .findByCustomerIdAndServiceTypeAndStatus(
                        customerId,
                        plan.getServiceType(),
                        SubscriptionStatus.ACTIVE
                )
                .ifPresent(s -> {
                    throw new BusinessException("Active subscription already exists for this service type");
                });

        Subscription subscription = Subscription.builder()
                .customer(customer)
                .plan(plan)
                .status(SubscriptionStatus.ACTIVE)
                .serviceType(plan.getServiceType())
                .build();

        return subscriptionRepository.save(subscription);
    }

    @Override
    public List<Subscription> getCustomerSubscriptions(Long customerId) {
        return subscriptionRepository.findByCustomerId(customerId);
    }

    @Override
    @Transactional
    public Subscription changePlan(Long customerId, Long newPlanId) {

        Plan newPlan = planRepository.findById(newPlanId)
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found"));

        Subscription current = subscriptionRepository
                .findByCustomerIdAndServiceTypeAndStatus(
                        customerId,
                        newPlan.getServiceType(),
                        SubscriptionStatus.ACTIVE
                )
                .orElseThrow(() -> new BusinessException("No active subscription to change"));

        // 🔥 RULE: same operator
        if (!current.getPlan().getOperator().getId()
                .equals(newPlan.getOperator().getId())) {
            throw new BusinessException("Plan change must be within same operator");
        }

        // 🔥 RULE: same service type (already ensured by query, but double safety)
        if (!current.getServiceType().equals(newPlan.getServiceType())) {
            throw new BusinessException("Cannot change to different service type");
        }

        current.setPlan(newPlan);

        return subscriptionRepository.save(current);
    }

    @Override
    @Transactional
    public void cancelSubscription(Long customerId, Long subscriptionId) {

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        if (!subscription.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("Unauthorized action");
        }

        if (subscription.getStatus() == SubscriptionStatus.CANCELLED) {
            throw new BusinessException("Subscription already cancelled");
        }

        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setCancellationDate(LocalDateTime.now());

        subscriptionRepository.save(subscription);
    }
}