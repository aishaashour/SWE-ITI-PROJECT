package com.gym.backend.gym.service;

import com.gym.backend.gym.Equipment;
import com.gym.backend.gym.EquipmentRepository;
import com.gym.backend.gym.Gym;
import com.gym.backend.gym.GymRepository;
import com.gym.backend.gym.OperatingHours;
import com.gym.backend.gym.OperatingHoursRepository;
import com.gym.backend.gym.dto.GymCreateRequest;
import com.gym.backend.gym.dto.GymUpdateRequest;
import com.gym.backend.user.Administrator;
import com.gym.backend.user.AdministratorRepository;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GymService {
    private final GymRepository gymRepository;
    private final AdministratorRepository administratorRepository;
    private final OperatingHoursRepository operatingHoursRepository;
    private final EquipmentRepository equipmentRepository;


    public GymService(
            GymRepository gymRepository,
            AdministratorRepository administratorRepository,
            OperatingHoursRepository operatingHoursRepository,
            EquipmentRepository equipmentRepository
    ) {
        this.gymRepository = gymRepository;
        this.administratorRepository = administratorRepository;
        this.operatingHoursRepository = operatingHoursRepository;
        this.equipmentRepository = equipmentRepository;
    }

    @Transactional
    public Gym createGym(String administratorEmail, GymCreateRequest request) {
        String email = administratorEmail.strip().toLowerCase(Locale.ROOT);
        Administrator creator = administratorRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Only administrators can create a gym"));

        Gym gym = gymRepository.save(new Gym(
                request.name(),
                request.location(),
                request.contactPhone(),
                request.contactEmail(),
                creator
        ));

        request.operatingHours().forEach(hours ->
                operatingHoursRepository.save(new OperatingHours(
                        gym, hours.dayOfWeek(), hours.openTime(), hours.closeTime()
                )));

        request.equipment().forEach(item ->
                equipmentRepository.save(new Equipment(
                        gym, item.name(), item.category(), item.quantity()
                )));

        return gym;
    }


    @Transactional
    public Gym updateGym(String administratorEmail, Long gymId, GymUpdateRequest request) {
        String email = administratorEmail.strip().toLowerCase(Locale.ROOT);
        Administrator administrator = administratorRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Only administrators can update a gym"));

        Gym gym = gymRepository.findById(gymId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gym not found"));

        if (!gymRepository.existsByIdAndAdministratorsId(gymId, administrator.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not an administrator of this gym");
        }

        gym.setName(request.name());
        gym.setLocation(request.location());
        gym.setContactPhone(request.contactPhone());
        gym.setContactEmail(request.contactEmail());

        operatingHoursRepository.findAllByGymId(gymId).forEach(operatingHoursRepository::delete);
        request.operatingHours().forEach(hours ->
                operatingHoursRepository.save(new OperatingHours(
                        gym, hours.dayOfWeek(), hours.openTime(), hours.closeTime()
                )));

        equipmentRepository.findAllByGymId(gymId).forEach(equipmentRepository::delete);
        request.equipment().forEach(item ->
                equipmentRepository.save(new Equipment(
                        gym, item.name(), item.category(), item.quantity()
                )));

        return gymRepository.save(gym);
    }


}