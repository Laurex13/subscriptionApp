package com.subscription.subscriptionapi.controller;

import com.subscription.subscriptionapi.entity.Plan;
import com.subscription.subscriptionapi.enums.ServiceType;
import com.subscription.subscriptionapi.repository.PlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
public class PlanController {

    private final PlanRepository planRepository;

    // CUSTOMER: active plans
    @GetMapping
    public List<Plan> getActivePlans() {
        return planRepository.findByActiveTrue();
    }

    // CUSTOMER: by service type
    @GetMapping("/type/{type}")
    public List<Plan> getByType(@PathVariable ServiceType type) {
        return planRepository.findByActiveTrueAndServiceType(type);
    }

    // CUSTOMER: by operator
    @GetMapping("/operator/{operatorId}")
    public List<Plan> getByOperator(@PathVariable Long operatorId) {
        return planRepository.findByOperatorId(operatorId);
    }

    // ADMIN: create
    @PostMapping
    public Plan create(@RequestBody Plan plan) {
        return planRepository.save(plan);
    }

    // ADMIN: update
    @PutMapping("/{id}")
    public Plan update(@PathVariable Long id, @RequestBody Plan updated) {

        Plan plan = planRepository.findById(id).orElseThrow();

        plan.setName(updated.getName());
        plan.setPrice(updated.getPrice());
        plan.setActive(updated.isActive());
        plan.setDataLimit(updated.getDataLimit());

        return planRepository.save(plan);
    }

    // ADMIN: delete
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        planRepository.deleteById(id);
    }
}