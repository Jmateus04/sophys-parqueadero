package io.github.jmateus04.parqueadero.model;

import io.github.jmateus04.parqueadero.model.enums.Rol;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioTest {

	private static final OffsetDateTime AHORA = OffsetDateTime.parse("2026-12-03T10:00:00-05:00");

	private Usuario usuario(Rol rol) {
		return new Usuario("prueba", "Usuario de prueba", "prueba@correo.co", "$2a$10$hash", rol, AHORA);
	}

	@Test
	void elOperadorSeBloqueaAlTercerIntentoFallido() {
		Usuario operador = usuario(Rol.OPERADOR);

		operador.registrarIntentoFallido();
		operador.registrarIntentoFallido();
		assertTrue(operador.puedeIniciarSesion(), "con dos intentos todavía puede entrar");

		operador.registrarIntentoFallido();
		assertTrue(operador.isBloqueado());
		assertFalse(operador.puedeIniciarSesion());
	}

	@Test
	void elAdministradorNuncaSeBloquea() {
		Usuario admin = usuario(Rol.ADMIN);

		for (int i = 0; i < 10; i++) {
			admin.registrarIntentoFallido();
		}

		assertFalse(admin.isBloqueado());
		assertEquals(Usuario.MAX_INTENTOS_FALLIDOS, admin.getIntentosFallidos(), "el contador no pasa de 3");
	}

	@Test
	void unAccesoExitosoReiniciaLosIntentos() {
		Usuario operador = usuario(Rol.OPERADOR);
		operador.registrarIntentoFallido();
		operador.registrarIntentoFallido();

		operador.registrarAccesoExitoso(AHORA);

		assertEquals(0, operador.getIntentosFallidos());
		assertEquals(AHORA, operador.getUltimoAcceso());
	}

	@Test
	void desbloquearDejaLaCuentaComoNueva() {
		Usuario operador = usuario(Rol.OPERADOR);
		for (int i = 0; i < 3; i++) {
			operador.registrarIntentoFallido();
		}

		operador.desbloquear();

		assertTrue(operador.puedeIniciarSesion());
		assertEquals(0, operador.getIntentosFallidos());
	}
}
