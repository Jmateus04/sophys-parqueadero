package io.github.jmateus04.parqueadero.model.enums;

/**
 * Qué se está cobrando en un pago.
 * Se guarda como texto ({@code EnumType.STRING}): los valores deben coincidir
 * con el CHECK de la columna en {@code V1__esquema_inicial.sql}.
 */
public enum ConceptoPago {
	ESTADIA, MENSUALIDAD, REPOSICION_TARJETA
}
