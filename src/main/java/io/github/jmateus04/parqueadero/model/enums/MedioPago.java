package io.github.jmateus04.parqueadero.model.enums;

/**
 * Medio con el que se paga en la caseta.
 * Se guarda como texto ({@code EnumType.STRING}): los valores deben coincidir
 * con el CHECK de la columna en {@code V1__esquema_inicial.sql}.
 */
public enum MedioPago {
	EFECTIVO, TARJETA_CREDITO, NEQUI, DAVIPLATA, DALE
}
