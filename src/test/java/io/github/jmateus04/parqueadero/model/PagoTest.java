package io.github.jmateus04.parqueadero.model;

import io.github.jmateus04.parqueadero.model.enums.ConceptoPago;
import io.github.jmateus04.parqueadero.model.enums.Franquicia;
import io.github.jmateus04.parqueadero.model.enums.MedioPago;
import io.github.jmateus04.parqueadero.model.enums.TipoDocumento;
import io.github.jmateus04.parqueadero.model.enums.TipoPuesto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PagoTest {

	private static final OffsetDateTime AHORA = OffsetDateTime.parse("2026-12-03T10:00:00-05:00");

	private Estadia estadiaCerrada() {
		Tarifa tarifa = new Tarifa(new BigDecimal("130"), null, AHORA.minusDays(1));
		Estadia estadia = new Estadia(new Vehiculo("ABC123", null, AHORA), new Puesto("C-01", TipoPuesto.CUBIERTO),
				tarifa, null, null, AHORA.minusMinutes(30));
		estadia.cerrar(AHORA, null);
		return estadia;
	}

	@Test
	void elPagoDeUnaEstadiaCobraSuValor() {
		Pago pago = Pago.deEstadia(estadiaCerrada(), MedioPago.NEQUI, null, "NQ-778", null, AHORA);

		assertEquals(ConceptoPago.ESTADIA, pago.getConcepto());
		assertEquals(new BigDecimal("3900.00"), pago.getValorTotal());
	}

	@Test
	void laFranquiciaSoloVaConTarjetaDeCredito() {
		Estadia estadia = estadiaCerrada();

		assertThrows(IllegalArgumentException.class,
				() -> Pago.deEstadia(estadia, MedioPago.EFECTIVO, Franquicia.VISA, null, null, AHORA));
		assertThrows(IllegalArgumentException.class,
				() -> Pago.deEstadia(estadia, MedioPago.TARJETA_CREDITO, null, null, null, AHORA));
	}

	@Test
	void noSePagaUnaEstadiaAbierta() {
		Tarifa tarifa = new Tarifa(new BigDecimal("130"), null, AHORA.minusDays(1));
		Estadia abierta = new Estadia(new Vehiculo("XYZ789", null, AHORA), new Puesto("C-02", TipoPuesto.CUBIERTO),
				tarifa, null, null, AHORA);

		assertThrows(IllegalStateException.class,
				() -> Pago.deEstadia(abierta, MedioPago.EFECTIVO, null, null, null, AHORA));
	}

	@Test
	void elPagoDeMensualidadLlevaElDescuento() {
		Cliente cliente = new Cliente(TipoDocumento.CC, "1000000000", "Ana", "Pérez", null, null, AHORA);
		Vehiculo vehiculo = new Vehiculo("ABC123", cliente, AHORA);
		Mensualidad mensualidad = new Mensualidad(cliente, Set.of(vehiculo), LocalDate.of(2026, 12, 1),
				LocalDate.of(2026, 12, 31), new BigDecimal("180000"), new BigDecimal("15"), AHORA);

		Pago pago = Pago.deMensualidad(mensualidad, MedioPago.EFECTIVO, null, null, null, AHORA);

		assertEquals(new BigDecimal("180000.00"), pago.getValorBase());
		assertEquals(new BigDecimal("27000.00"), pago.getDescuento());
		assertEquals(new BigDecimal("153000.00"), pago.getValorTotal());
	}
}
