package com.disaster.config;

import com.disaster.service.AuthService;
import com.disaster.service.DisasterService;
import com.disaster.servlet.AuthServlet;
import com.disaster.servlet.DisasterServlet;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers custom HttpServlets with Spring Boot embedded Tomcat.
 */
@Configuration
public class ServletConfig {

    @Bean
    public ServletRegistrationBean<AuthServlet> authServletRegistration(AuthService authService, ObjectMapper objectMapper) {
        ServletRegistrationBean<AuthServlet> bean = new ServletRegistrationBean<>(
                new AuthServlet(authService, objectMapper), "/api/auth/*");
        bean.setLoadOnStartup(1);
        return bean;
    }

    @Bean
    public ServletRegistrationBean<DisasterServlet> disasterServletRegistration(DisasterService disasterService,
                                                                              ObjectMapper objectMapper) {
        ServletRegistrationBean<DisasterServlet> bean = new ServletRegistrationBean<>(
                new DisasterServlet(disasterService, objectMapper), "/api/disaster/*");
        bean.setLoadOnStartup(2);
        return bean;
    }
}
