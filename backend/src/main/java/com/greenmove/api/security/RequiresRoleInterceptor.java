package com.greenmove.api.security;

import java.util.Arrays;

import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RequiresRoleInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        // Si el handler no es un método de un controlador, se permite la petición sin validar roles
        if (!(handler instanceof HandlerMethod method)) {
            return true;
        }

        // Busca la anotación @RequiresRole en el método
        RequiresRole annotation = method.getMethodAnnotation(RequiresRole.class);

        // Si no está en el método, la busca en la clase
        if (annotation == null) {
            annotation = method.getBeanType().getAnnotation(RequiresRole.class);
        }

        // Si no está ni en el método ni en la clase, cualquier usuario autenticado puede entrar
        if (annotation == null) {
            return true;
        }

        Object rol = request.getAttribute("rolID");

        // Verifica que el atributo rolID exista y sea un Long (lo pone el filtro JWT)
        if (!(rol instanceof Long rolId)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Usuario no autenticado\"}");
            return false;
        }

        // Verifica si el rol del usuario coincide con alguno de los roles permitidos en la anotación
        boolean hasRol = Arrays.stream(annotation.value()).anyMatch(role -> role.getId().equals(rolId));

        // Si no tiene el rol requerido, responde 403 (sin permiso)
        if (!hasRol) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"No tienes permisos para realizar esta accion\"}");
            return false;
        }

        return true;
    }
}
