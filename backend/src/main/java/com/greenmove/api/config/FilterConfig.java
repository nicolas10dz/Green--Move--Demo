package com.greenmove.api.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.greenmove.api.filter.JwtValidationFilter;

@Configuration // Fábrica de beans
public class FilterConfig {
    @Bean
    FilterRegistrationBean<JwtValidationFilter> jwtFilter(JwtValidationFilter jwtValidationFilter) {

        // Se crea el registro del bean para el filtro
        FilterRegistrationBean<JwtValidationFilter> registrationBean = new FilterRegistrationBean<>();

        // Filtro con el que Spring valida el token JWT en cada petición
        registrationBean.setFilter(jwtValidationFilter);

        // El filtro se ejecuta para todas las rutas de la aplicación
        registrationBean.addUrlPatterns("/*");

        // Prioridad
        registrationBean.setOrder(1);

        return registrationBean;
    }
}
