package com.greenmove.api.dto;

import lombok.Data;

@Data
public class RegisterRequestDTO {
    private String nombre;
    private String correo;
    private String telefono;
    private String contrasena;
    private String rol;
}
