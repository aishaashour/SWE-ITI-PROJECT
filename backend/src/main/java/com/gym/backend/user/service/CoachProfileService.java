package com.gym.backend.user.service;

import com.gym.backend.user.Coach;
import com.gym.backend.user.CoachRepository;
import com.gym.backend.user.Specialization;
import com.gym.backend.user.dto.CoachProfileRequest;
import com.gym.backend.user.dto.CoachProfileResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CoachProfileService {

    private final CoachRepository coachRepository;

    public CoachProfileService(CoachRepository coachRepository) {
        this.coachRepository = coachRepository;
    }

    @Transactional(readOnly = true)
    public CoachProfileResponse getProfile(String email) {
        return CoachProfileResponse.from(findCoach(email));
    }

    @Transactional
    public CoachProfileResponse updateProfile(String email, CoachProfileRequest request) {
        Coach coach = findCoach(email);
        coach.setFullName(request.fullName().strip());
        coach.setPhone(request.phone().strip());
        coach.setBio(request.bio());
        coach.getSpecializations().clear();
        request.specializations().forEach(name ->
                coach.getSpecializations().add(Specialization.valueOf(name)));
        return CoachProfileResponse.from(coach);
    }

    private Coach findCoach(String email) {
        return coachRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Only coaches have a coach profile"));
    }
}