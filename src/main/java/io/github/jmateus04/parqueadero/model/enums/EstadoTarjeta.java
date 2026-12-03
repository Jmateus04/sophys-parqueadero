package io.github.jmateus04.parqueadero.model.enums;

/**
 * Estado de una tarjeta de proximidad.
 * Se guarda como texto ({@code EnumType.STRING}): los valores deben coincidir
 * con el CHECK de la columna en {@code V1__esquema_inicial.sql}.
 */
public enum EstadoTarjeta {
	ACTIVA, PERDIDA, INACTIVA
}
