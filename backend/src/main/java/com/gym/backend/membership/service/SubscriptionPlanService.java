package com.gym.backend.membership.service;

import com.gym.backend.gym.Gym;
import com.gym.backend.gym.GymRepository;
import com.gym.backend.membership.SubscriptionPlan;
import com.gym.backend.membership.SubscriptionPlanRepository;
import com.gym.backend.membership.dto.SubscriptionPlanRequest;
import com.gym.backend.membership.dto.SubscriptionPlanResponse;
import com.gym.backend.user.Administrator;
import com.gym.backend.user.AdministratorRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class SubscriptionPlanService {

    private final SubscriptionPlanRepository planRepository;
    private final GymRepository gymRepository;
    private final AdministratorRepository administratorRepository;

    public SubscriptionPlanService(SubscriptionPlanRepository planRepository,
                                   GymRepository gymRepository,
                                   AdministratorRepository administratorRepository) {
        this.planRepository = planRepository;
        this.gymRepository = gymRepository;
        this.administratorRepository = administratorRepository;
    }

    @Transactional(readOnly = true)
    public List<SubscriptionPlanResponse> list(String email, Long gymId) {
        requireAdministrator(email, gymId);
        return planRepository.findAllByGymId(gymId).stream()
                .sorted(Comparator.comparing(SubscriptionPlan::getId))
                .map(SubscriptionPlanResponse::from)
                .toList();
    }

    public SubscriptionPlanResponse create(String email, Long gymId, SubscriptionPlanRequest request) {
        Gym gym = requireAdministrator(email, gymId);
        SubscriptionPlan plan = planRepository.save(new SubscriptionPlan(
                gym, request.name().strip(), request.durationDays(), request.price()));
        return SubscriptionPlanResponse.from(plan);
    }

    public SubscriptionPlanResponse update(String email, Long gymId, Long planId,
                                           SubscriptionPlanRequest request) {
        requireAdministrator(email, gymId);
        SubscriptionPlan plan = findPlan(planId, gymId);
        plan.setName(request.name().strip());
        plan.setDurationDays(request.durationDays());
        plan.setPrice(request.price());
        return SubscriptionPlanResponse.from(plan);
    }

    // Only the flag changes, so existing subscriptions are not touched.
    public SubscriptionPlanResponse setActive(String email, Long gymId, Long planId, boolean active) {
        requireAdministrator(email, gymId);
        SubscriptionPlan plan = findPlan(planId, gymId);
        plan.setActive(active);
        return SubscriptionPlanResponse.from(plan);
    }

    private Gym requireAdministrator(String email, Long gymId) {
        Administrator administrator = administratorRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Only administrators can manage plans"));
        Gym gym = gymRepository.findById(gymId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gym not found"));
        if (!gymRepository.existsByIdAndAdministratorsId(gymId, administrator.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not an administrator of this gym");
        }
        return gym;
    }

    private SubscriptionPlan findPlan(Long planId, Long gymId) {
        return planRepository.findByIdAndGymId(planId, gymId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plan not found"));
    }
}