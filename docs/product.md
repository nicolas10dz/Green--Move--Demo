# Producto

## Problema
Las personas necesitan pedir viajes en vehículos de movilidad sostenible, y el sistema debe calcular el precio, registrar el pago y dar métricas al administrador.

## Usuarios (roles)
- **Pasajero:** solicita, sigue, califica y paga viajes.
- **Conductor:** registra su vehículo, acepta y realiza viajes.
- **Administrador:** gestiona tarifas y consulta métricas.

## Dentro del alcance
- Registro e inicio de sesión.
- Vehículos de los conductores.
- Tarifas.
- Viajes con estados: solicitado, aceptado, en_curso, finalizado y cancelado.
- Pagos (efectivo, tarjeta, nequi, daviplata).
- Métricas para el administrador.
- Notificaciones por correo y chat con agente de IA (otras specs).

## Reglas de negocio
- Precio del viaje = el mayor valor entre (tarifa_base + distancia_km x valor_km) y tarifa_minima.
- La calificación del viaje va de 1 a 5 y la pone el pasajero.
- Un viaje tiene como máximo un pago.
- La contraseña se guarda cifrada.

## Fuera del alcance
- Mapas y cálculo automático de distancia.
- Pasarela de pagos real.
- Recuperación de contraseña.