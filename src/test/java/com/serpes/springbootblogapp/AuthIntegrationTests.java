package com.serpes.springbootblogapp;

import com.serpes.springbootblogapp.models.Account;
import com.serpes.springbootblogapp.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountRepository accountRepository;

    @Test
    void anonymousUserCannotAccessCreatePostPage() throws Exception {
        mockMvc.perform(get("/posts/new"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void registerCreatesRoleUserAndEncodedPassword() throws Exception {
        String email = "new.user@domain.com";

        mockMvc.perform(post("/register")
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .param("firstName", "New")
                        .param("lastName", "User")
                        .param("email", email)
                        .param("password", "securePass1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        Account created = accountRepository.findOneByEmailIgnoreCase(email).orElseThrow();
        assertThat(created.getPassword()).isNotEqualTo("securePass1");
        assertThat(created.getPassword()).startsWith("$2");
        assertThat(created.getAuthorities())
                .extracting("name")
                .contains("ROLE_USER");
    }

    @Test
    void duplicateRegistrationShowsError() throws Exception {
        String email = "duplicate.user@domain.com";

        mockMvc.perform(post("/register")
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .param("firstName", "First")
                        .param("lastName", "User")
                        .param("email", email)
                        .param("password", "securePass1"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/register")
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .param("firstName", "Second")
                        .param("lastName", "User")
                        .param("email", email)
                        .param("password", "securePass1"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("registrationError"));
    }
}
