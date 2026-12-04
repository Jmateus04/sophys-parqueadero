package io.github.jmateus04.parqueadero.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TarifaTest {

	private static final OffsetDateTime INICIO = OffsetDateTime.parse("2026-12-01T00:00:00-05:00");

	@Test
	void unaTarifaNuevaEstaVigente() {
		Tarifa tarifa = new Tarifa(new BigDecimal("130.00"), null, INICIO);

		assertTrue(tarifa.estaVigente());
		assertNull(tarifa.getVigenteHasta());
		assertEquals(new BigDecimal("130.00"), tarifa.getValorMinuto());
		assertEquals(INICIO, tarifa.getVigenteDesde());
		assertNull(tarifa.getUsuario());
	}

	@Test
	void alCerrarlaDejaDeEstarVigente() {
		Tarifa tarifa = new Tarifa(new BigDecimal("130"), null, INICIO);
		OffsetDateTime cierre = INICIO.plusDays(10);

		tarifa.cerrar(cierre);

		assertFalse(tarifa.estaVigente());
		assertEquals(cierre, tarifa.getVigenteHasta());
	}

	@Test
	void noSeCierraDosVecesNiAntesDeEmpezar() {
		Tarifa tarifa = new Tarifa(new BigDecimal("130"), null, INICIO);

		assertThrows(IllegalArgumentException.class, () -> tarifa.cerrar(INICIO));
		tarifa.cerrar(INICIO.plusDays(1));
		assertThrows(IllegalStateException.class, () -> tarifa.cerrar(INICIO.plusDays(2)));
	}

	@Test
	void elValorPorMinutoDebeSerPositivo() {
		assertThrows(IllegalArgumentException.class, () -> new Tarifa(BigDecimal.ZERO, null, INICIO));
		assertThrows(IllegalArgumentException.class, () -> new Tarifa(new BigDecimal("-5"), null, INICIO));
		assertThrows(IllegalArgumentException.class, () -> new Tarifa(null, null, INICIO));
	}
}
