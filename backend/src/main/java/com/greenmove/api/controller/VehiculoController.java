package com.greenmove.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.greenmove.api.dto.VehiculoRequestDTO;
import com.greenmove.api.dto.VehiculoResponseDTO;
import com.greenmove.api.enums.RolEnum;
import com.greenmove.api.security.RequiresRole;
import com.greenmove.api.service.VehiculoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/vehiculos")
@RequiredArgsConstructor
public class VehiculoController {
    private final VehiculoService vehiculoService;

    /**
     * Registra un vehículo del conductor que hace la petición.
     *
     * @return 201 con el vehículo; 400 si falta un campo; 409 si la placa ya existe
     */
    @PostMapping
    @RequiresRole({ RolEnum.CONDUCTOR })
    public ResponseEntity<VehiculoResponseDTO> crear(@RequestAttribute("userId") Long userId,
            @RequestBody VehiculoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculoService.crear(userId.intValue(), request));
    }

    /**
     * Lista vehículos: el conductor ve los suyos y el administrador todos.
     */
    @GetMapping
    @RequiresRole({ RolEnum.CONDUCTOR, RolEnum.ADMINISTRADOR })
    public ResponseEntity<List<VehiculoResponseDTO>> listar(@RequestAttribute("userId") Long userId,
            @RequestAttribute("rol") String rol) {
        return ResponseEntity.ok(vehiculoService.listar(userId.intValue(), rol));
    }
}
