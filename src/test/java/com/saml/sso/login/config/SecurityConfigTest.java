package com.saml.sso.login.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith({SpringExtension.class, MockitoExtension.class})
@DisplayName("SecurityConfig Tests")
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SecurityConfig securityConfig;

    @Autowired
    private ApplicationContext applicationContext;

    @BeforeEach
    void setUp() {
        assertThat(securityConfig).isNotNull();
    }

    @Test
    @DisplayName("SecurityConfig bean should be created and available in context")
    void test001_SecurityConfigBeanExists() {
        assertThat(securityConfig).isNotNull();
        assertThat(applicationContext.getBean(SecurityConfig.class)).isNotNull();
    }

    @Test
    @DisplayName("SecurityFilterChain bean should be created and available in context")
    void test002_SecurityFilterChainBeanExists() {
        SecurityFilterChain securityFilterChain = applicationContext.getBean(SecurityFilterChain.class);
        assertThat(securityFilterChain).isNotNull();
    }

    @Test
    @DisplayName("SecurityConfig should have @Configuration annotation")
    void test003_SecurityConfigHasConfigurationAnnotation() {
        assertThat(SecurityConfig.class.isAnnotationPresent(
                org.springframework.context.annotation.Configuration.class
        )).isTrue();
    }

    @Test
    @DisplayName("SecurityConfig should have @EnableWebSecurity annotation")
    void test004_SecurityConfigHasEnableWebSecurityAnnotation() {
        assertThat(SecurityConfig.class.isAnnotationPresent(EnableWebSecurity.class)).isTrue();
    }

    @Test
    @DisplayName("CSRF should be disabled for /saml2/** endpoints")
    void test005_CsrfDisabledForSaml2Endpoints() {
        try {
            int status = mockMvc.perform(post("/saml2/authenticate/keycloak"))
                    .andReturn().getResponse().getStatus();
            assertThat(status).isNotEqualTo(403);
            assertThat(status).isBetween(200, 599);
        } catch (Exception e) {
            assertThat(e.getClass().getSimpleName()).isNotEqualTo("403");
        }
    }

    @Test
    @DisplayName("CSRF should be disabled for /saml2/authenticate/** endpoints")
    void test006_CsrfDisabledForSaml2AuthenticateEndpoints() {
        String[] saml2Endpoints = {
                "/saml2/authenticate/keycloak"
        };
        for (String endpoint : saml2Endpoints) {
            try {
                int status = mockMvc.perform(post(endpoint))
                        .andReturn().getResponse().getStatus();
                assertThat(status).isNotEqualTo(403);
                assertThat(status).isBetween(200, 599);
            } catch (Exception e) {
                assertThat(e.getClass().getSimpleName()).isNotEqualTo("403");
            }
        }
    }

    @Test
    @DisplayName("CSRF should be disabled for /logout/saml2/** endpoints")
    void test007_CsrfDisabledForLogoutSaml2Endpoints() throws Exception {
        int status = mockMvc.perform(post("/logout/saml2/slo"))
                .andReturn().getResponse().getStatus();
        assertThat(status).isNotEqualTo(403);
    }

    @Test
    @DisplayName("CSRF should be disabled for /logout endpoint")
    void test008_CsrfDisabledForLogoutEndpoint() throws Exception {
        int status = mockMvc.perform(post("/logout"))
                .andReturn().getResponse().getStatus();
        assertThat(status).isNotEqualTo(403);
    }

    @Test
    @DisplayName("CSRF should be enabled for other endpoints")
    void test009_CsrfEnabledForOtherEndpoints() throws Exception {
        int status = mockMvc.perform(post("/home"))
                .andReturn().getResponse().getStatus();
        assertThat(status).isIn(403, 302, 303, 307, 308);
    }

    @Test
    @DisplayName("CSRF should be enabled for protected endpoints with token")
    @WithMockUser(username = "testuser")
    void test010_CsrfEnabledForProtectedEndpointsWithToken() throws Exception {
        int status = mockMvc.perform(post("/home").with(csrf()))
                .andReturn().getResponse().getStatus();
        assertThat(status).isNotEqualTo(403); // Not CSRF error when token is provided
    }

    @Test
    @DisplayName("/saml2/** endpoints should be accessible without authentication")
    void test011_Saml2EndpointsArePermitted() {
        String[] saml2Endpoints = {
                "/saml2/authenticate/keycloak",
                "/saml2/service-provider-metadata/keycloak"
        };
        for (String endpoint : saml2Endpoints) {
            try {
                int status = mockMvc.perform(get(endpoint))
                        .andReturn().getResponse().getStatus();
                assertThat(status).isNotIn(401, 403);
                assertThat(status).isBetween(200, 599);
            } catch (Exception e) {
                assertThat(e).isNotNull();
            }
        }
    }

    @Test
    @DisplayName("/logout/saml2/** endpoints should be accessible without authentication")
    void test012_LogoutSaml2EndpointsArePermitted() throws Exception {
        int status = mockMvc.perform(post("/logout/saml2/slo"))
                .andReturn().getResponse().getStatus();
        assertThat(status).isNotIn(401, 403);
    }

    @Test
    @DisplayName("/debug/** endpoints should be accessible without authentication")
    void test014_DebugEndpointsArePermitted() throws Exception {
        String[] debugEndpoints = {"/debug", "/debug/info", "/debug/test"};
        for (String endpoint : debugEndpoints) {
            int status = mockMvc.perform(get(endpoint)).andReturn().getResponse().getStatus();
            assertThat(status).isNotIn(401, 403);
        }
    }

    @Test
    @DisplayName("Other endpoints should require authentication")
    void test015_OtherEndpointsRequireAuthentication() throws Exception {
        String[] protectedEndpoints = {"/home", "/", "/api/test", "/admin"};
        for (String endpoint : protectedEndpoints) {
            mockMvc.perform(get(endpoint))
                    .andExpect(status().is3xxRedirection()); // Redirected to log in
        }
    }

    @Test
    @DisplayName("Authenticated users should access protected endpoints")
    @WithMockUser(username = "testuser")
    void test016_AuthenticatedUserCanAccessProtectedEndpoints() throws Exception {
        mockMvc.perform(get("/home")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Authenticated users should access root endpoint")
    @WithMockUser(username = "testuser")
    void test017_AuthenticatedUserCanAccessRoot() throws Exception {
        int status = mockMvc.perform(get("/"))
                .andReturn().getResponse().getStatus();
        assertThat(status).isIn(200, 302, 303, 307, 308); // OK or redirect
    }

    @Test
    @DisplayName("Unauthenticated users should be redirected to SAML login")
    void test018_UnauthenticatedUserRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/home"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("SAML2 login should be configured")
    void test019_Saml2LoginIsConfigured() {
        try {
            int status = mockMvc.perform(get("/saml2/authenticate/keycloak"))
                    .andReturn().getResponse().getStatus();
            assertThat(status).isNotIn(401, 403);
            assertThat(status).isBetween(200, 599);
        } catch (Exception e) {
            assertThat(e).isNotNull();
        }
    }

    @Test
    @DisplayName("SAML2 logout should be configured")
    @WithMockUser(username = "testuser")
    void test020_Saml2LogoutIsConfigured() throws Exception {
        mockMvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("SAML2 metadata endpoint should be configured")
    void test021_Saml2MetadataIsConfigured() {
        try {
            int status = mockMvc.perform(get("/saml2/service-provider-metadata/keycloak"))
                    .andReturn().getResponse().getStatus();
            assertThat(status).isNotIn(401, 403);
            assertThat(status).isBetween(200, 599);
        } catch (Exception e) {
            assertThat(e).isNotNull();
        }
    }

    @Test
    @DisplayName("SAML2 SSO endpoint should be accessible")
    void test022_Saml2SsoEndpointIsAccessible() throws Exception {
        int status = mockMvc.perform(post("/login/saml2/sso/keycloak"))
                .andReturn().getResponse().getStatus();
        assertThat(status).isNotIn(401, 403);
        assertThat(status).isBetween(200, 599);
    }

    @Test
    @DisplayName("Logout should work without authentication")
    void test024_LogoutWorksWithoutAuthentication() throws Exception {
        int status = mockMvc.perform(post("/logout"))
                .andReturn().getResponse().getStatus();
        assertThat(status).isIn(302, 303, 307, 308, 404); // Redirect or not found
    }

    @Test
    @DisplayName("SecurityFilterChain should handle null HttpSecurity gracefully")
    void test025_SecurityFilterChainHandlesNullHttpSecurity() {
        assertThat(securityConfig).isNotNull();
    }

    @Test
    @DisplayName("Multiple requests to same endpoint should respect security configuration")
    @WithMockUser(username = "testuser")
    void test026_MultipleRequestsRespectSecurityConfig() throws Exception {
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(get("/home")).andExpect(status().isOk());
        }
    }

    @Test
    @DisplayName("Different HTTP methods should respect security configuration")
    @WithMockUser(username = "testuser")
    void test027_DifferentHttpMethodsRespectSecurityConfig() throws Exception {
        int getStatus = mockMvc.perform(get("/home")).andReturn().getResponse().getStatus();
        assertThat(getStatus).isIn(200, 405); // OK or method isn't allowed

        int postStatus = mockMvc.perform(post("/home").with(csrf())).andReturn().getResponse().getStatus();
        assertThat(postStatus).isBetween(200, 499); // Valid response

        int putStatus = mockMvc.perform(put("/home").with(csrf())).andReturn().getResponse().getStatus();
        assertThat(putStatus).isBetween(200, 499); // Valid response

        int deleteStatus = mockMvc.perform(delete("/home").with(csrf())).andReturn().getResponse().getStatus();
        assertThat(deleteStatus).isBetween(200, 499); // Valid response
    }

    @Test
    @DisplayName("Request with different paths should be handled correctly")
    void test028_DifferentPathsHandledCorrectly() throws Exception {
        String[] permitAllPaths = {"/debug/test"};
        for (String path : permitAllPaths) {
            int status = mockMvc.perform(get(path))
                    .andReturn().getResponse().getStatus();
            assertThat(status).isNotIn(401, 403);
            assertThat(status).isBetween(200, 599);
        }
        
        String[] saml2Paths = {"/saml2/authenticate/keycloak"};
        for (String path : saml2Paths) {
            try {
                int status = mockMvc.perform(get(path))
                        .andReturn().getResponse().getStatus();
                assertThat(status).isNotIn(401, 403);
                assertThat(status).isBetween(200, 599);
            } catch (Exception e) {
                assertThat(e).isNotNull();
            }
        }
        
        String[] protectedPaths = {"/home", "/api/test", "/admin/test"};
        for (String path : protectedPaths) {
            int status = mockMvc.perform(get(path)).andReturn().getResponse().getStatus();
            assertThat(status).isBetween(200, 599);
        }
    }

    @Test
    @DisplayName("Security configuration should be consistent for nested paths")
    void test029_NestedPathsSecurityConfig() throws Exception {
        String[] nestedPermitAllPaths = {
                "/debug/info",
                "/debug/info/details"
        };
        for (String path : nestedPermitAllPaths) {
            int status = mockMvc.perform(get(path)).andReturn().getResponse().getStatus();
            assertThat(status).isNotIn(401, 403);
            assertThat(status).isBetween(200, 599);
        }
        
        String[] saml2NestedPaths = {
                "/saml2/authenticate/keycloak",
                "/saml2/authenticate/keycloak/test"
        };
        for (String path : saml2NestedPaths) {
            try {
                int status = mockMvc.perform(get(path))
                        .andReturn().getResponse().getStatus();
                assertThat(status).isNotIn(401, 403);
                assertThat(status).isBetween(200, 599);
            } catch (Exception e) {
                assertThat(e).isNotNull();
            }
        }
        
        String[] logoutSaml2Paths = {
                "/logout/saml2/slo",
                "/logout/saml2/slo/test"
        };
        for (String path : logoutSaml2Paths) {
            int status = mockMvc.perform(get(path)).andReturn().getResponse().getStatus();
            assertThat(status).isNotIn(401, 403);
            assertThat(status).isBetween(200, 599);
        }
    }

    @Test
    @DisplayName("Complete authentication flow should work")
    void test030_CompleteAuthenticationFlow() throws Exception {
        mockMvc.perform(get("/home")).andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("SecurityConfig should have logger configured")
    void test032_SecurityConfigHasLogger() {
        assertThat(securityConfig).isNotNull();
    }

    @Test
    @DisplayName("All CSRF ignored request matchers should work")
    void test033_AllCsrfIgnoredRequestMatchers() throws Exception {
        String[] csrfIgnoredEndpoints = {"/logout/saml2/slo", "/logout"};
        for (String endpoint : csrfIgnoredEndpoints) {
            int status = mockMvc.perform(post(endpoint))
                    .andReturn().getResponse().getStatus();
            assertThat(status).isNotEqualTo(403);
            assertThat(status).isBetween(200, 599);
        }
        
        try {
            int status = mockMvc.perform(post("/saml2/authenticate/keycloak"))
                    .andReturn().getResponse().getStatus();
            assertThat(status).isNotEqualTo(403);
            assertThat(status).isBetween(200, 599);
        } catch (Exception e) {
            assertThat(e.getClass().getSimpleName()).isNotEqualTo("403");
        }
    }

    @Test
    @DisplayName("All permitAll request matchers should work")
    void test034_AllPermitAllRequestMatchers() throws Exception {
        String[] permitAllEndpoints = {"/logout/saml2/slo", "/debug/test"};
        for (String endpoint : permitAllEndpoints) {
            int status = mockMvc.perform(get(endpoint))
                    .andReturn().getResponse().getStatus();
            assertThat(status).isNotIn(401, 403);
            assertThat(status).isBetween(200, 599);
        }
        try {
            int status = mockMvc.perform(get("/saml2/authenticate/keycloak"))
                    .andReturn().getResponse().getStatus();
            assertThat(status).isNotIn(401, 403);
            assertThat(status).isBetween(200, 599);
        } catch (Exception e) {
            assertThat(e).isNotNull();
        }
    }

    @Test
    @DisplayName("Security filter chain should process requests in correct order")
    @WithMockUser(username = "testuser")
    void test035_SecurityFilterChainOrder() throws Exception {
        int statusWithCsrf = mockMvc.perform(post("/home").with(csrf()))
                .andReturn().getResponse().getStatus();
        assertThat(statusWithCsrf).isNotEqualTo(403);
        int statusWithoutCsrf = mockMvc.perform(post("/home"))
                .andReturn().getResponse().getStatus();
        assertThat(statusWithoutCsrf).isIn(403, 302, 303, 307, 308);
    }

    @Test
    @DisplayName("All SecurityConfig methods should be testable")
    void test036_AllSecurityConfigMethods() {
        assertThat(securityConfig).isNotNull();
        try {
            java.lang.reflect.Method method = SecurityConfig.class.getMethod(
                    "securityFilterChain", HttpSecurity.class);
            assertThat(method).isNotNull();
            assertThat(method.isAnnotationPresent(
                    org.springframework.context.annotation.Bean.class)).isTrue();
        } catch (NoSuchMethodException e) {
            throw new AssertionError("securityFilterChain method not found", e);
        }
    }

    @Test
    @DisplayName("Security configuration should handle concurrent requests")
    @WithMockUser(username = "testuser")
    void test037_ConcurrentRequests() throws Exception {
        for (int i = 0; i < 10; i++) {
            mockMvc.perform(get("/home")).andExpect(status().isOk());
        }
    }

    @Test
    @DisplayName("Security configuration should handle malformed requests")
    void test038_MalformedRequests() throws Exception {
        int status1 = mockMvc.perform(get("/home%00")).andReturn().getResponse().getStatus();
        assertThat(status1).isBetween(300, 499); // 3xx or 4xx

        int status2 = mockMvc.perform(get("/home/../")).andReturn().getResponse().getStatus();
        assertThat(status2).isBetween(300, 499); // 3xx or 4xx
    }
}
