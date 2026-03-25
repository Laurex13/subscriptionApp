package com.subscription.subscriptionapi.service;


import com.subscription.subscriptionapi.entity.Subscription;

import java.util.List;

public interface SubscriptionService {

    Subscription subscribe(Long customerId, Long planId);

    List<Subscription> getCustomerSubscriptions(Long customerId);

    Subscription changePlan(Long customerId, Long newPlanId);

    void cancelSubscription(Long customerId, Long subscriptionId);
}