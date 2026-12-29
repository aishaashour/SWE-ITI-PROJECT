package com.gym.backend;

import com.gym.backend.user.Role;
import com.gym.backend.user.User;
import com.gym.backend.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@ActiveProfiles("dev")
class DevSeedTests {

    @Autowired UserRepository users;

    @Test
    void seedsOneUserPerRole() {
        assertThat(users.findAll()).extracting(User::getRole)
                .containsExactlyInAnyOrder(Role.ADMIN, Role.COACH, Role.CLIENT);
    }
}
