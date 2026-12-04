package io.github.jmateus04.parqueadero.model;

import io.github.jmateus04.parqueadero.model.enums.EstadoPuesto;
import io.github.jmateus04.parqueadero.model.enums.TipoDocumento;
import io.github.jmateus04.parqueadero.model.enums.TipoPuesto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EstadiaTest {

	private static final OffsetDateTime ENTRADA = OffsetDateTime.parse("2026-12-03T08:00:00-05:00");

	private final Tarifa tarifa = new Tarifa(new BigDecimal("130.00"), null, ENTRADA.minusDays(30));
	private final Vehiculo vehiculo = new Vehiculo("ABC123", null, ENTRADA);

	@Test
	void cobraCadaMinutoConLaTarifaDeLaEntrada() {
		Puesto puesto = new Puesto("C-01", TipoPuesto.CUBIERTO);
		Estadia estadia = new Estadia(vehiculo, puesto, tarifa, null, null, ENTRADA);

		estadia.cerrar(ENTRADA.plusMinutes(90), null);

		assertEquals(90, estadia.getMinutos());
		assertEquals(new BigDecimal("11700.00"), estadia.getValor());
	}

	@Test
	void laFraccionDeMinutoSeCobraCompleta() {
		assertEquals(2, Estadia.minutosCobrables(ENTRADA, ENTRADA.plusSeconds(61)));
		assertEquals(1, Estadia.minutosCobrables(ENTRADA, ENTRADA.plusSeconds(60)));
		assertEquals(1, Estadia.minutosCobrables(ENTRADA, ENTRADA), "mínimo un minuto");
	}

	@Test
	void entrarOcupaElPuestoYSalirLoLibera() {
		Puesto puesto = new Puesto("C-02", TipoPuesto.CUBIERTO);

		Estadia estadia = new Estadia(vehiculo, puesto, tarifa, null, null, ENTRADA);
		assertEquals(EstadoPuesto.OCUPADO, puesto.getEstado());

		estadia.cerrar(ENTRADA.plusMinutes(5), null);
		assertEquals(EstadoPuesto.LIBRE, puesto.getEstado());
	}

	@Test
	void noSePuedeEntrarAUnPuestoOcupado() {
		Puesto puesto = new Puesto("C-03", TipoPuesto.CUBIERTO);
		new Estadia(vehiculo, puesto, tarifa, null, null, ENTRADA);

		Vehiculo otro = new Vehiculo("XYZ789", null, ENTRADA);
		assertThrows(IllegalStateException.class, () -> new Estadia(otro, puesto, tarifa, null, null, ENTRADA));
	}

	@Test
	void conMensualidadNoSeCobra() {
		Cliente cliente = new Cliente(TipoDocumento.CC, "1000000000", "Ana", "Pérez", null, null, ENTRADA);
		Mensualidad mensualidad = new Mensualidad(cliente, Set.of(vehiculo), LocalDate.of(2026, 12, 1),
				LocalDate.of(2026, 12, 31), new BigDecimal("180000"), BigDecimal.ZERO, ENTRADA);
		Estadia estadia = new Estadia(vehiculo, new Puesto("C-04", TipoPuesto.CUBIERTO), tarifa, mensualidad, null, ENTRADA);

		estadia.cerrar(ENTRADA.plusHours(8), null);

		assertEquals(480, estadia.getMinutos());
		assertEquals(new BigDecimal("0.00"), estadia.getValor());
	}

	@Test
	void noSePuedeEntrarConUnaTarifaCerrada() {
		Tarifa vieja = new Tarifa(new BigDecimal("100"), null, ENTRADA.minusDays(60));
		vieja.cerrar(ENTRADA.minusDays(30));

		Puesto puesto = new Puesto("C-05", TipoPuesto.CUBIERTO);
		assertThrows(IllegalArgumentException.class, () -> new Estadia(vehiculo, puesto, vieja, null, null, ENTRADA));
	}

	@Test
	void noSePuedeCerrarDosVeces() {
		Estadia estadia = new Estadia(vehiculo, new Puesto("C-06", TipoPuesto.CUBIERTO), tarifa, null, null, ENTRADA);
		estadia.cerrar(ENTRADA.plusMinutes(10), null);

		assertThrows(IllegalStateException.class, () -> estadia.cerrar(ENTRADA.plusMinutes(20), null));
	}

	@Test
	void guardaQuienRegistraLaEntradaYLaSalida() {
		Usuario operador = new Usuario("op1", "Operador", "op1@sophys.co", "$2a$10$hash",
				io.github.jmateus04.parqueadero.model.enums.Rol.OPERADOR, ENTRADA);
		Puesto puesto = new Puesto("C-07", TipoPuesto.CUBIERTO);
		Estadia estadia = new Estadia(vehiculo, puesto, tarifa, null, operador, ENTRADA);
		assertEquals(true, estadia.estaAbierta());

		estadia.cerrar(ENTRADA.plusMinutes(15), operador);

		assertEquals(false, estadia.estaAbierta());
		assertEquals(vehiculo, estadia.getVehiculo());
		assertEquals(puesto, estadia.getPuesto());
		assertEquals(tarifa, estadia.getTarifa());
		assertEquals(null, estadia.getMensualidad());
		assertEquals(ENTRADA, estadia.getEntrada());
		assertEquals(ENTRADA.plusMinutes(15), estadia.getSalida());
		assertEquals(operador, estadia.getUsuarioEntrada());
		assertEquals(operador, estadia.getUsuarioSalida());
	}

	@Test
	void laSalidaNoPuedeSerAntesDeLaEntrada() {
		Estadia estadia = new Estadia(vehiculo, new Puesto("C-08", TipoPuesto.CUBIERTO), tarifa, null, null, ENTRADA);

		assertThrows(IllegalArgumentException.class, () -> estadia.cerrar(ENTRADA.minusMinutes(1), null));
	}
}
