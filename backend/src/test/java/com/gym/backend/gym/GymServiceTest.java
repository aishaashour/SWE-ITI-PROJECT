package com.gym.backend.gym;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.gym.backend.gym.Equipment;
import com.gym.backend.gym.EquipmentCategory;
import com.gym.backend.gym.EquipmentRepository;
import com.gym.backend.gym.Gym;
import com.gym.backend.gym.GymRepository;
import com.gym.backend.gym.OperatingHours;
import com.gym.backend.gym.OperatingHoursRepository;
import com.gym.backend.gym.dto.EquipmentRequest;
import com.gym.backend.gym.dto.GymUpdateRequest;
import com.gym.backend.gym.dto.OperatingHoursRequest;
import com.gym.backend.user.Administrator;
import com.gym.backend.user.AdministratorRepository;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.gym.backend.gym.service.GymService;

@ExtendWith(MockitoExtension.class)
class GymServiceTest {

    @Mock
    private GymRepository gymRepository;

    @Mock
    private AdministratorRepository administratorRepository;

    @Mock
    private OperatingHoursRepository operatingHoursRepository;

    @Mock
    private EquipmentRepository equipmentRepository;

    @Mock
    private Administrator administrator;

    @Mock
    private Gym gym;

    @InjectMocks
    private GymService gymService;

    @Test
    void updateGymAllowsAnAdministratorOfThatGym() {
        Long gymId = 7L;
        when(administratorRepository.findByEmail("admin@example.com"))
                .thenReturn(Optional.of(administrator));
        when(administrator.getId()).thenReturn(12L);
        when(gymRepository.findById(gymId)).thenReturn(Optional.of(gym));
        when(gymRepository.save(gym)).thenReturn(gym);
        when(gymRepository.existsByIdAndAdministratorsId(gymId, 12L)).thenReturn(true);
        when(operatingHoursRepository.findAllByGymId(gymId)).thenReturn(List.of());
        when(equipmentRepository.findAllByGymId(gymId)).thenReturn(List.of());

        GymUpdateRequest request = new GymUpdateRequest(
                "Updated Gym",
                "Cairo",
                "+201234567890",
                "gym@example.com",
                List.of(new OperatingHoursRequest(
                        DayOfWeek.MONDAY, LocalTime.of(6, 0), LocalTime.of(22, 0))),
                List.of(new EquipmentRequest("Treadmill", EquipmentCategory.CARDIO, 4))
        );

        Gym result = gymService.updateGym("ADMIN@example.com", gymId, request);

        assertSame(gym, result);
        verify(gym).setName("Updated Gym");
        verify(gym).setLocation("Cairo");
        verify(gym).setContactPhone("+201234567890");
        verify(gym).setContactEmail("gym@example.com");
        verify(operatingHoursRepository).save(any(OperatingHours.class));
        verify(equipmentRepository).save(any(Equipment.class));
        verify(gymRepository).save(gym);
    }

    @Test
    void updateGymRejectsAnAdministratorNotAssignedToThatGym() {
        Long gymId = 7L;
        when(administratorRepository.findByEmail("admin@example.com"))
                .thenReturn(Optional.of(administrator));
        when(administrator.getId()).thenReturn(12L);
        when(gymRepository.findById(gymId)).thenReturn(Optional.of(gym));
        when(gymRepository.existsByIdAndAdministratorsId(gymId, 12L)).thenReturn(false);

        GymUpdateRequest request = new GymUpdateRequest(
                "Updated Gym",
                "Cairo",
                "+201234567890",
                "gym@example.com",
                List.of(),
                List.of()
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> gymService.updateGym("admin@example.com", gymId, request)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verifyNoInteractions(operatingHoursRepository, equipmentRepository);
    }
}