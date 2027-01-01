package com.gym.backend.user.service;

import com.gym.backend.user.Client;
import com.gym.backend.user.ClientRepository;
import com.gym.backend.user.dto.ClientProfileRequest;
import com.gym.backend.user.dto.ClientProfileResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ClientProfileService {

    private final ClientRepository clientRepository;

    public ClientProfileService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public ClientProfileResponse getProfile(String email) {
        return ClientProfileResponse.from(findClient(email));
    }

    @Transactional
    public ClientProfileResponse updateProfile(String email, ClientProfileRequest request) {
        Client client = findClient(email);
        client.setFullName(request.fullName().strip());
        client.setPhone(request.phone().strip());
        client.setDateOfBirth(request.dateOfBirth());
        client.setHeightCm(request.heightCm());
        client.setWeightKg(request.weightKg());
        client.setFitnessGoals(request.fitnessGoals());
        return ClientProfileResponse.from(client);
    }

    private Client findClient(String email) {
        return clientRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Only clients have a client profile"));
    }
}