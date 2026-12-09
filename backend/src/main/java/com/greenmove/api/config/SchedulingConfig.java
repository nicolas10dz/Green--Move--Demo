package com.greenmove.api.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Activa las tareas programadas (@Scheduled), como la expiración de viajes solicitados.
 * Va en su propia clase de configuración para que no se active en las pruebas @WebMvcTest.
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
