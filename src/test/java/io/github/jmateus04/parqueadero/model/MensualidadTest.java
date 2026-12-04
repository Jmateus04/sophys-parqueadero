package io.github.jmateus04.parqueadero.model;

import io.github.jmateus04.parqueadero.model.enums.EstadoMensualidad;
import io.github.jmateus04.parqueadero.model.enums.TipoDocumento;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MensualidadTest {

	private static final OffsetDateTime AHORA = OffsetDateTime.parse("2026-12-01T09:00:00-05:00");
	private static final LocalDate INICIO = LocalDate.of(2026, 12, 1);
	private static final LocalDate FIN = LocalDate.of(2026, 12, 31);

	private final Cliente cliente = new Cliente(TipoDocumento.CC, "1000000000", "Ana", "Pérez",
			"ana@correo.co", "3001234567", AHORA);
	private final Vehiculo carro = new Vehiculo("ABC123", cliente, AHORA);

	private Mensualidad mensualidad(BigDecimal base, BigDecimal pct) {
		return new Mensualidad(cliente, Set.of(carro), INICIO, FIN, base, pct, AHORA);
	}

	@Test
	void aplicaElDescuentoAlValorBase() {
		Mensualidad m = mensualidad(new BigDecimal("360000"), new BigDecimal("10"));

		assertEquals(new BigDecimal("324000.00"), m.getValorTotal());
		assertEquals(new BigDecimal("10"), m.getDescuentoPct());
		assertEquals(new BigDecimal("360000"), m.getValorBase());
		assertEquals(EstadoMensualidad.ACTIVA, m.getEstado());
		assertEquals(cliente, m.getCliente());
		assertEquals(Set.of(carro), m.getVehiculos());
		assertEquals(INICIO, m.getFechaInicio());
		assertEquals(FIN, m.getFechaFin());
		assertEquals(AHORA, m.getCreadoEn());
	}

	@Test
	void redondeaElDescuentoACentavos() {
		assertEquals(new BigDecimal("94.99"), Mensualidad.calcularTotal(new BigDecimal("99.99"), new BigDecimal("5")));
	}

	@Test
	void cubreLasFechasDelPeriodoIncluyendoLosExtremos() {
		Mensualidad m = mensualidad(new BigDecimal("180000"), BigDecimal.ZERO);

		assertTrue(m.cubreFecha(INICIO));
		assertTrue(m.cubreFecha(FIN));
		assertFalse(m.cubreFecha(INICIO.minusDays(1)));
		assertFalse(m.cubreFecha(FIN.plusDays(1)));
		assertTrue(m.cubreVehiculo(carro));
		assertFalse(m.cubreVehiculo(new Vehiculo("XYZ789", null, AHORA)));
	}

	@Test
	void canceladaOVencidaYaNoCubre() {
		Mensualidad cancelada = mensualidad(new BigDecimal("180000"), BigDecimal.ZERO);
		cancelada.cancelar();
		assertEquals(EstadoMensualidad.CANCELADA, cancelada.getEstado());
		assertFalse(cancelada.cubreFecha(INICIO.plusDays(5)));

		Mensualidad vencida = mensualidad(new BigDecimal("180000"), BigDecimal.ZERO);
		vencida.marcarVencida();
		assertEquals(EstadoMensualidad.VENCIDA, vencida.getEstado());
		assertFalse(vencida.cubreFecha(INICIO.plusDays(5)));
	}

	@Test
	void rechazaDatosInvalidos() {
		BigDecimal base = new BigDecimal("180000");
		Set<Vehiculo> ninguno = Set.of();
		Set<Vehiculo> uno = Set.of(carro);

		assertThrows(IllegalArgumentException.class, () -> new Mensualidad(cliente, ninguno, INICIO, FIN, base, BigDecimal.ZERO, AHORA));
		assertThrows(IllegalArgumentException.class, () -> new Mensualidad(cliente, uno, FIN, INICIO, base, BigDecimal.ZERO, AHORA));
		assertThrows(IllegalArgumentException.class, () -> new Mensualidad(cliente, uno, INICIO, FIN, BigDecimal.ZERO, BigDecimal.ZERO, AHORA));
		assertThrows(IllegalArgumentException.class, () -> new Mensualidad(cliente, uno, INICIO, FIN, base, new BigDecimal("101"), AHORA));
		assertThrows(IllegalArgumentException.class, () -> new Mensualidad(cliente, uno, INICIO, FIN, base, new BigDecimal("-1"), AHORA));
	}
}
