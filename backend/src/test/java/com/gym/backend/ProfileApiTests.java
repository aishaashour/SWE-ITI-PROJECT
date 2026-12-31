package com.gym.backend;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gym.backend.user.Client;
import com.gym.backend.user.Coach;
import com.gym.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProfileApiTests {

    private static final String CLIENT = "profile-client@test.com";
    private static final String COACH = "profile-coach@test.com";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository users;

    @BeforeEach
    void createUsers() {
        users.save(new Client("Test Client", CLIENT, "hash", "0100"));
        users.save(new Coach("Test Coach", COACH, "hash", "0100"));
    }

    private static RequestPostProcessor as(String email) {
        return jwt().jwt(token -> token.claim("email", email));
    }

    @Test
    void clientCanUpdateAndViewOwnProfile() throws Exception {
        mvc.perform(put("/api/clients/me").with(as(CLIENT)).contentType(MediaType.APPLICATION_JSON).content("""
                        {"fullName":"New Name","phone":"0111","dateOfBirth":"2000-05-20","heightCm":170}"""))
                .andExpect(status().isOk());
        users.flush();
        mvc.perform(get("/api/clients/me").with(as(CLIENT)))
                .andExpect(jsonPath("$.fullName").value("New Name"))
                .andExpect(jsonPath("$.heightCm").value(170.0));
    }

    @Test
    void coachCanSetSpecializations() throws Exception {
        mvc.perform(put("/api/coaches/me").with(as(COACH)).contentType(MediaType.APPLICATION_JSON).content("""
                        {"fullName":"Coach","phone":"0111","specializations":["YOGA"]}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.specializations[0]").value("YOGA"));
        users.flush();
    }

    @Test
    void unknownSpecializationIsRejected() throws Exception {
        mvc.perform(put("/api/coaches/me").with(as(COACH)).contentType(MediaType.APPLICATION_JSON).content("""
                        {"fullName":"Coach","phone":"0111","specializations":["DANCING"]}"""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void negativeHeightIsRejected() throws Exception {
        mvc.perform(put("/api/clients/me").with(as(CLIENT)).contentType(MediaType.APPLICATION_JSON).content("""
                        {"fullName":"Name","phone":"0111","heightCm":-1}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.heightCm").exists());
    }

    @Test
    void otherRoleIsForbidden() throws Exception {
        mvc.perform(get("/api/clients/me").with(as(COACH))).andExpect(status().isForbidden());
    }

    @Test
    void anonymousUserIsUnauthorized() throws Exception {
        mvc.perform(get("/api/clients/me")).andExpect(status().isUnauthorized());
    }
}