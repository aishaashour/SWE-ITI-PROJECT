package com.gym.backend;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gym.backend.gym.Gym;
import com.gym.backend.gym.GymRepository;
import com.gym.backend.user.Administrator;
import com.gym.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SubscriptionPlanApiTests {

    private static final String OWNER = "plan-owner@test.com";
    private static final String OTHER = "plan-other@test.com";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository users;

    @Autowired
    private GymRepository gyms;

    private String url;

    @BeforeEach
    void createGym() {
        Administrator owner = users.save(new Administrator("Owner", OWNER, "hash", "0100"));
        users.save(new Administrator("Other", OTHER, "hash", "0100"));
        Gym gym = gyms.save(new Gym("Gym", "Cairo", "0100", "gym@test.com", owner));
        url = "/api/gyms/" + gym.getId() + "/subscription-plans";
    }

    private static RequestPostProcessor as(String email) {
        return jwt().jwt(token -> token.claim("email", email));
    }

    private ResultActions create(String email, String price) throws Exception {
        return mvc.perform(post(url).with(as(email)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Monthly\",\"durationDays\":30,\"price\":" + price + "}"));
    }

    @Test
    void administratorCanCreatePlan() throws Exception {
        create(OWNER, "300")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void zeroPriceIsRejected() throws Exception {
        create(OWNER, "0").andExpect(status().isBadRequest());
    }

    @Test
    void anotherGymsAdministratorIsForbidden() throws Exception {
        create(OTHER, "300").andExpect(status().isForbidden());
    }

    @Test
    void unknownPlanIsNotFound() throws Exception {
        mvc.perform(patch(url + "/999999/status").with(as(OWNER))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"active\":false}"))
                .andExpect(status().isNotFound());
    }
}