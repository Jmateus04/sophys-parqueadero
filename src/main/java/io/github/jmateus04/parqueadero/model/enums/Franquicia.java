package io.github.jmateus04.parqueadero.model.enums;

/**
 * Franquicia de la tarjeta de crédito. Diners no recibe descuento en mensualidades.
 * Se guarda como texto ({@code EnumType.STRING}): los valores deben coincidir
 * con el CHECK de la columna en {@code V1__esquema_inicial.sql}.
 */
public enum Franquicia {
	VISA, MASTERCARD, AMEX, DINERS
}
