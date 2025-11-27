package com.saml.sso.login.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.saml2.provider.service.authentication.Saml2AuthenticatedPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    private static final Logger logger = LoggerFactory.getLogger(HomeController.class);

    @Value("${server.name}")
    private String serverName;

    @GetMapping("/")
    public String index(HttpServletRequest request) {
        logger.info("HomeController.index() called");
        logger.info("Session ID: {}", request.getSession().getId());
        logger.info("Request URI: {}", request.getRequestURI());
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth.getPrincipal() instanceof String)) {
            logger.info("User is authenticated: {}", auth.getName());
            logger.info("Redirecting to /home");
        } else {
            logger.info("User is not authenticated, will be redirected to login");
        }
        return "redirect:/home";
    }

    @GetMapping("/home")
    public String home(@AuthenticationPrincipal Saml2AuthenticatedPrincipal principal, 
                       Model model,
                       HttpServletRequest request,
                       HttpSession session) {
        logger.info("HomeController.home() called");
        logger.info("Home Session ID: {}", session.getId());
        logger.info("Home Request URI: {}", request.getRequestURI());
        
        if (principal != null) {
            String username = principal.getName();
            logger.info("User authenticated: {}", username);
            logger.info("Principal class: {}", principal.getClass().getName());
            logger.info("Principal attributes: {}", principal.getAttributes());
            model.addAttribute("serverName", serverName);
            model.addAttribute("username", username);
        } else {
            logger.warn("Principal is null in home endpoint");
        }
        
        return "home";
    }

    @GetMapping("/login")
    public String login(HttpServletRequest request) {
        logger.info("HomeController.login() called");
        logger.info("Login Request URI: {}", request.getRequestURI());
        return "redirect:/saml2/authenticate/keycloak";
    }
}

