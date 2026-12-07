package com.greenmove.api.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.greenmove.api.dto.LoginRequestDTO;
import com.greenmove.api.dto.LoginResponseDTO;
import com.greenmove.api.dto.MessageResponseDTO;
import com.greenmove.api.dto.RefreshTokenResponseDTO;
import com.greenmove.api.dto.RegisterRequestDTO;
import com.greenmove.api.entity.Usuario;
import com.greenmove.api.enums.RolEnum;
import com.greenmove.api.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final PasswordEncoder passwordEncoder;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;

    public MessageResponseDTO register(RegisterRequestDTO request) {
        if (isBlank(request.getNombre()) || isBlank(request.getCorreo()) || isBlank(request.getTelefono())
                || isBlank(request.getContrasena()) || isBlank(request.getRol())) {
            throw new RuntimeException("Todos los campos son obligatorios");
        }

        // El administrador no se puede registrar: viene de los datos de prueba
        if (!RolEnum.PASAJERO.getValor().equals(request.getRol())
                && !RolEnum.CONDUCTOR.getValor().equals(request.getRol())) {
            throw new RuntimeException("El rol debe ser pasajero o conductor");
        }

        if (usuarioRepository.findByCorreo(request.getCorreo()).isPresent()) {
            throw new RuntimeException("Este correo ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setCorreo(request.getCorreo());
        usuario.setTelefono(request.getTelefono());
        usuario.setContrasena(passwordEncoder.encode(request.getContrasena()));
        usuario.setRol(request.getRol());
        usuarioRepository.save(usuario);

        MessageResponseDTO response = new MessageResponseDTO();
        response.setMessage("Registro exitoso");
        return response;
    }

    public LoginResponseDTO login(LoginRequestDTO request) {
        Usuario usuario = usuarioRepository.findByCorreo(request.getCorreo())
                .orElseThrow(() -> new RuntimeException("Este usuario no se encuentra registrado"));

        if (!passwordEncoder.matches(request.getContrasena(), usuario.getContrasena())) {
            throw new RuntimeException("Contraseña incorrecta");
        }

        String jwt = jwtService.generateToken(
                usuario.getIdUsuario().longValue(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol());

        LoginResponseDTO response = new LoginResponseDTO();
        response.setJwt(jwt);
        response.setMessage("Inicio de sesión exitoso");
        return response;
    }

    /**
     * Este método es para el refresco del token
     *
     * @param token jwt viejo
     * @return nuevo token
     */
    public RefreshTokenResponseDTO refreshToken(String token) throws Exception {
        String jwt = jwtService.refreshToken(token);
        RefreshTokenResponseDTO response = new RefreshTokenResponseDTO();
        response.setMessage("ok");
        response.setJwt(jwt);
        return response;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

}
