package io.github.jmateus04.parqueadero.model.enums;

/**
 * Tipo de puesto: 84 cubiertos y 22 descubiertos.
 * Se guarda como texto ({@code EnumType.STRING}): los valores deben coincidir
 * con el CHECK de la columna en {@code V1__esquema_inicial.sql}.
 */
public enum TipoPuesto {
	CUBIERTO, DESCUBIERTO
}
