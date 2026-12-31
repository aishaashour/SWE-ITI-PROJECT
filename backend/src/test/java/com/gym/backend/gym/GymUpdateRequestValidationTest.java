package com.gym.backend.gym;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.gym.backend.gym.dto.EquipmentRequest;
import com.gym.backend.gym.dto.GymUpdateRequest;
import com.gym.backend.gym.dto.OperatingHoursRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class GymUpdateRequestValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @Test
    void requiresBothCollections() {
        var violations = validator.validate(request(null, null));

        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("operatingHours")));
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("equipment")));
    }

    @Test
    void allowsEmptyCollections() {
        assertTrue(validator.validate(request(List.of(), List.of())).isEmpty());
    }

    @Test
    void validatesNestedItems() {
        var hours = List.of(new OperatingHoursRequest(null, null, null));
        var equipment = List.of(new EquipmentRequest("", null, -1));

        var violations = validator.validate(request(hours, equipment));

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().startsWith("operatingHours[0].")));
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().startsWith("equipment[0].")));
    }

    private GymUpdateRequest request(
            List<OperatingHoursRequest> operatingHours,
            List<EquipmentRequest> equipment
    ) {
        return new GymUpdateRequest(
                "Test Gym",
                "Cairo",
                "01000000000",
                "gym@example.com",
                operatingHours,
                equipment
        );
    }
}