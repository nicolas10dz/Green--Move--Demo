package com.greenmove.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.greenmove.api.dto.MetricasResponseDTO;
import com.greenmove.api.enums.RolEnum;
import com.greenmove.api.security.RequiresRole;
import com.greenmove.api.service.MetricasService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/metricas")
@RequiredArgsConstructor
public class MetricasController {
    private final MetricasService metricasService;

    /** Métricas del sistema (solo administrador). */
    @GetMapping
    @RequiresRole({ RolEnum.ADMINISTRADOR })
    public ResponseEntity<MetricasResponseDTO> obtener() {
        return ResponseEntity.ok(metricasService.obtener());
    }
}
