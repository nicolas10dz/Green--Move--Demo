package com.greenmove.api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.greenmove.api.dto.VehiculoRequestDTO;
import com.greenmove.api.dto.VehiculoResponseDTO;
import com.greenmove.api.entity.Vehiculo;
import com.greenmove.api.enums.RolEnum;
import com.greenmove.api.exception.ConflictoException;
import com.greenmove.api.exception.ValidacionException;
import com.greenmove.api.repository.VehiculoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VehiculoService {

    private final VehiculoRepository vehiculoRepository;

    /**
     * Registra un vehículo a nombre del conductor que hace la petición.
     *
     * @param idConductor id del conductor (sale del token)
     * @param request     placa, marca, modelo y color
     * @throws ValidacionException si falta un campo o es más largo que su columna
     * @throws ConflictoException  si la placa ya está registrada
     */
    public VehiculoResponseDTO crear(Integer idConductor, VehiculoRequestDTO request) {
        String placa = obligatorio(request.getPlaca(), "placa", 10);
        String marca = obligatorio(request.getMarca(), "marca", 50);
        String modelo = obligatorio(request.getModelo(), "modelo", 50);
        String color = obligatorio(request.getColor(), "color", 30);

        // La base también lo rechaza (placa UNIQUE); se revisa antes para dar un mensaje claro
        if (vehiculoRepository.existsByPlaca(placa)) {
            throw new ConflictoException("La placa ya está registrada");
        }

        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setIdConductor(idConductor);
        vehiculo.setPlaca(placa);
        vehiculo.setMarca(marca);
        vehiculo.setModelo(modelo);
        vehiculo.setColor(color);
        return VehiculoResponseDTO.from(vehiculoRepository.save(vehiculo));
    }

    /**
     * Lista vehículos: el administrador ve todos; el conductor, solo los suyos.
     *
     * @param idUsuario id del usuario (sale del token)
     * @param rol       rol del usuario (sale del token)
     */
    public List<VehiculoResponseDTO> listar(Integer idUsuario, String rol) {
        List<Vehiculo> vehiculos = RolEnum.ADMINISTRADOR.getValor().equals(rol)
                ? vehiculoRepository.findAll()
                : vehiculoRepository.findByIdConductor(idUsuario);
        return vehiculos.stream().map(VehiculoResponseDTO::from).toList();
    }

    private String obligatorio(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("El campo " + campo + " es obligatorio");
        }
        String limpio = valor.trim();
        if (limpio.length() > maximo) {
            throw new ValidacionException("El campo " + campo + " admite máximo " + maximo + " caracteres");
        }
        return limpio;
    }
}
