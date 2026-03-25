package com.subscription.subscriptionapi.dto;

import jakarta.validation.constraints.NotNull;

public record SubscriptionRequestDto(

        @NotNull
        Long customerId,

        @NotNull
        Long planId
) {}