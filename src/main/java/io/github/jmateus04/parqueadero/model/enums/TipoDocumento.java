package io.github.jmateus04.parqueadero.model.enums;

/**
 * Tipo de documento de identidad del cliente.
 * Se guarda como texto ({@code EnumType.STRING}): los valores deben coincidir
 * con el CHECK de la columna en {@code V1__esquema_inicial.sql}.
 */
public enum TipoDocumento {
	CC, CE, NIT, PAS
}
