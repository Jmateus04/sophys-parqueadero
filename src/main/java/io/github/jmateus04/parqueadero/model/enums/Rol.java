package io.github.jmateus04.parqueadero.model.enums;

/**
 * Rol de un usuario del sistema. Solo el operador puede quedar bloqueado.
 * Se guarda como texto ({@code EnumType.STRING}): los valores deben coincidir
 * con el CHECK de la columna en {@code V1__esquema_inicial.sql}.
 */
public enum Rol {
	ADMIN, OPERADOR
}
