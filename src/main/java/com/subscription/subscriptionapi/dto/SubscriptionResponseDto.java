package com.subscription.subscriptionapi.dto;

import com.subscription.subscriptionapi.enums.SubscriptionStatus;
import java.time.LocalDateTime;

public record SubscriptionResponseDto(
        Long id,
        Long customerId,
        Long planId,
        String planName,
        SubscriptionStatus status,
        LocalDateTime cancellationDate
) {}