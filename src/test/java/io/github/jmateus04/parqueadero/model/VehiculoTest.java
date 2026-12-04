package io.github.jmateus04.parqueadero.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VehiculoTest {

	@Test
	void normalizaLaPlaca() {
		assertEquals("ABC123", Vehiculo.normalizarPlaca(" abc-123 "));
		assertEquals("ABC12D", Vehiculo.normalizarPlaca("abc 12d"));
	}

	@Test
	void rechazaPlacasConFormatoInvalido() {
		assertThrows(IllegalArgumentException.class, () -> Vehiculo.normalizarPlaca("AB1234"));
		assertThrows(IllegalArgumentException.class, () -> Vehiculo.normalizarPlaca("ABC1234"));
		assertThrows(IllegalArgumentException.class, () -> Vehiculo.normalizarPlaca(null));
	}
}
