package com.greenmove.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.greenmove.api.dto.PagoRequestDTO;
import com.greenmove.api.dto.PagoResponseDTO;
import com.greenmove.api.enums.RolEnum;
import com.greenmove.api.security.RequiresRole;
import com.greenmove.api.service.PagoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
public class PagoController {
    private final PagoService pagoService;

    /**
     * El pasajero paga un viaje finalizado (solo pasajero).
     *
     * @return 201 con el pago; 400 método no válido; 403 viaje de otro pasajero;
     *         409 viaje no finalizado o ya pagado
     */
    @PostMapping
    @RequiresRole({ RolEnum.PASAJERO })
    public ResponseEntity<PagoResponseDTO> registrar(@RequestAttribute("userId") Long userId,
            @RequestBody PagoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pagoService.registrar(userId.intValue(), request));
    }

    /**
     * Pago de un viaje (su pasajero, su conductor o el administrador).
     *
     * @return 200 con el pago; 403 si no es del viaje; 404 si el viaje no existe o no tiene pago
     */
    @GetMapping
    public ResponseEntity<PagoResponseDTO> consultar(@RequestParam("idViaje") Integer idViaje,
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("rol") String rol) {
        return ResponseEntity.ok(pagoService.consultar(idViaje, userId.intValue(), rol));
    }
}
