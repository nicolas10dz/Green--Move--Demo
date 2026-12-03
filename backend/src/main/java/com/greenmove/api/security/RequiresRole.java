package com.greenmove.api.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.greenmove.api.enums.RolEnum;

/**
 * Se pone en un método de un controlador para indicar qué roles pueden usarlo.
 * Ejemplo: @RequiresRole({RolEnum.ADMINISTRADOR})
 *
 * @Target: la anotación se usa en métodos (y en clases, ver RequiresRoleInterceptor)
 * @Retention RUNTIME: está activa siempre en tiempo de ejecución
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiresRole {

    RolEnum[] value();
}
