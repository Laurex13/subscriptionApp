package com.subscription.subscriptionapi.controller;

import com.subscription.subscriptionapi.dto.SubscriptionRequestDto;
import com.subscription.subscriptionapi.dto.SubscriptionResponseDto;
import com.subscription.subscriptionapi.entity.Subscription;
import com.subscription.subscriptionapi.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping
    public SubscriptionResponseDto subscribe(@Valid @RequestBody SubscriptionRequestDto request) {

        Subscription sub = subscriptionService.subscribe(
                request.customerId(),
                request.planId()
        );

        return mapToDto(sub);
    }

    @GetMapping("/{customerId}")
    public List<SubscriptionResponseDto> getCustomerSubscriptions(@PathVariable Long customerId) {

        return subscriptionService.getCustomerSubscriptions(customerId)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    @PutMapping("/change")
    public SubscriptionResponseDto changePlan(@Valid @RequestBody SubscriptionRequestDto request) {

        Subscription sub = subscriptionService.changePlan(
                request.customerId(),
                request.planId()
        );

        return mapToDto(sub);
    }

    @DeleteMapping("/{customerId}/{subscriptionId}")
    public void cancel(
            @PathVariable Long customerId,
            @PathVariable Long subscriptionId
    ) {
        subscriptionService.cancelSubscription(customerId, subscriptionId);
    }

    private SubscriptionResponseDto mapToDto(Subscription sub) {
        return new SubscriptionResponseDto(
                sub.getId(),
                sub.getCustomer().getId(),
                sub.getPlan().getId(),
                sub.getPlan().getName(),
                sub.getStatus(),
                sub.getCancellationDate()
        );
    }
}