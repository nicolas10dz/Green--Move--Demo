package com.greenmove.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.greenmove.api.dto.TarifaRequestDTO;
import com.greenmove.api.dto.TarifaResponseDTO;
import com.greenmove.api.enums.RolEnum;
import com.greenmove.api.security.RequiresRole;
import com.greenmove.api.service.TarifaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tarifas")
@RequiredArgsConstructor
public class TarifaController {
    private final TarifaService tarifaService;

    /** Lista todas las tarifas (cualquier usuario autenticado). */
    @GetMapping
    public ResponseEntity<List<TarifaResponseDTO>> listar() {
        return ResponseEntity.ok(tarifaService.listar());
    }

    /** Devuelve la tarifa activa (cualquier usuario autenticado); 404 si no hay. */
    @GetMapping("/activa")
    public ResponseEntity<TarifaResponseDTO> activa() {
        return ResponseEntity.ok(tarifaService.obtenerActiva());
    }

    /** Crea una tarifa inactiva (solo administrador). */
    @PostMapping
    @RequiresRole({ RolEnum.ADMINISTRADOR })
    public ResponseEntity<TarifaResponseDTO> crear(@RequestBody TarifaRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tarifaService.crear(request));
    }

    /** Edita una tarifa (solo administrador). */
    @PutMapping("/{id}")
    @RequiresRole({ RolEnum.ADMINISTRADOR })
    public ResponseEntity<TarifaResponseDTO> editar(@PathVariable Integer id, @RequestBody TarifaRequestDTO request) {
        return ResponseEntity.ok(tarifaService.editar(id, request));
    }

    /** Activa una tarifa y deja inactivas las demás (solo administrador). */
    @PatchMapping("/{id}/activar")
    @RequiresRole({ RolEnum.ADMINISTRADOR })
    public ResponseEntity<TarifaResponseDTO> activar(@PathVariable Integer id) {
        return ResponseEntity.ok(tarifaService.activar(id));
    }
}
