package io.github.jmateus04.parqueadero.model.enums;

/**
 * Estado actual de un puesto.
 * Se guarda como texto ({@code EnumType.STRING}): los valores deben coincidir
 * con el CHECK de la columna en {@code V1__esquema_inicial.sql}.
 */
public enum EstadoPuesto {
	LIBRE, OCUPADO, FUERA_DE_SERVICIO
}
