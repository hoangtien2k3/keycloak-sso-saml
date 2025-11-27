package com.saml.sso.login.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.saml2.provider.service.authentication.Saml2AuthenticatedPrincipal;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.ui.Model;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith({SpringExtension.class, MockitoExtension.class})
class HomeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HomeController homeController;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @WithMockUser
    void testIndexWithAuthenticatedUser() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home"));
    }

    @Test
    @WithAnonymousUser
    void testIndexWithAnonymousUser() throws Exception {
        var result = mockMvc.perform(get("/")).andReturn();
        int status = result.getResponse().getStatus();
        assertThat(status).isBetween(300, 399);
        String redirectUrl = result.getResponse().getRedirectedUrl();
        if (redirectUrl != null) {
            assertThat(redirectUrl).matches(".*(/home|/login|saml2/authenticate).*");
        }
    }

    @Test
    void testIndexWithNullAuthentication() {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        SecurityContextHolder.setContext(context);
        
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession()).thenReturn(session);
        when(request.getRequestURI()).thenReturn("/");
        when(session.getId()).thenReturn("test-session-id");
        
        String result = homeController.index(request);
        assertThat(result).isEqualTo("redirect:/home");
    }

    @Test
    void testIndexWithStringPrincipal() {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn("anonymousUser");
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession()).thenReturn(session);
        when(request.getRequestURI()).thenReturn("/");
        when(session.getId()).thenReturn("test-session-id");
        
        String result = homeController.index(request);
        assertThat(result).isEqualTo("redirect:/home");
    }

    @Test
    void testIndexWithNotAuthenticated() {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(false);
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession()).thenReturn(session);
        when(request.getRequestURI()).thenReturn("/");
        when(session.getId()).thenReturn("test-session-id");
        
        String result = homeController.index(request);
        assertThat(result).isEqualTo("redirect:/home");
    }

    @Test
    void testHomeWithPrincipal() {
        Saml2AuthenticatedPrincipal principal = mock(Saml2AuthenticatedPrincipal.class);
        when(principal.getName()).thenReturn("testuser");
        Map<String, List<Object>> attributes = Collections.singletonMap("email", Collections.singletonList("test@example.com"));
        when(principal.getAttributes()).thenReturn(attributes);

        Model model = mock(Model.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);

        when(request.getRequestURI()).thenReturn("/home");
        when(session.getId()).thenReturn("test-session-id");

        String viewName = homeController.home(principal, model, request, session);
        assertThat(viewName).isEqualTo("home");
        verify(model).addAttribute("username", "testuser");
        verify(model).addAttribute(eq("serverName"), any(String.class));
        verify(principal).getAttributes();
    }

    @Test
    void testHomeWithNullPrincipal() {
        Model model = mock(Model.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);

        when(request.getRequestURI()).thenReturn("/home");
        when(session.getId()).thenReturn("test-session-id");

        String viewName = homeController.home(null, model, request, session);
        assertThat(viewName).isEqualTo("home");
        verify(model, never()).addAttribute(eq("username"), any());
        verify(model, never()).addAttribute(eq("serverName"), any());
    }

    @Test
    void testHomeWithPrincipalAndEmptyAttributes() {
        Saml2AuthenticatedPrincipal principal = mock(Saml2AuthenticatedPrincipal.class);
        when(principal.getName()).thenReturn("testuser");
        when(principal.getAttributes()).thenReturn(Collections.emptyMap());

        Model model = mock(Model.class);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);

        when(request.getRequestURI()).thenReturn("/home");
        when(session.getId()).thenReturn("test-session-id");

        String viewName = homeController.home(principal, model, request, session);
        assertThat(viewName).isEqualTo("home");
        verify(model).addAttribute("username", "testuser");
        verify(model).addAttribute(eq("serverName"), any(String.class));
        verify(principal).getAttributes();
    }

    @Test
    @WithMockUser
    void testHomeEndpointViaMockMvc() throws Exception {
        mockMvc.perform(get("/home"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"));
    }

    @Test
    void testLoginMethod() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/login");
        String result = homeController.login(request);
        assertThat(result).isEqualTo("redirect:/saml2/authenticate/keycloak");
        verify(request).getRequestURI();
    }

    @Test
    void testLoginEndpointViaMockMvc() throws Exception {
        var result = mockMvc.perform(get("/login")).andReturn();
        assertThat(result.getResponse().getStatus()).isIn(200, 302, 301, 303, 307, 308);
    }

    @Test
    void testLoginWithDifferentRequestUri() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/login?param=value");
        String result = homeController.login(request);
        assertThat(result).isEqualTo("redirect:/saml2/authenticate/keycloak");
    }
}

