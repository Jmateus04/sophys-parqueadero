package io.github.jmateus04.parqueadero.model;

import io.github.jmateus04.parqueadero.model.enums.ConceptoPago;
import io.github.jmateus04.parqueadero.model.enums.EstadoPuesto;
import io.github.jmateus04.parqueadero.model.enums.EstadoTarjeta;
import io.github.jmateus04.parqueadero.model.enums.Franquicia;
import io.github.jmateus04.parqueadero.model.enums.MedioPago;
import io.github.jmateus04.parqueadero.model.enums.Rol;
import io.github.jmateus04.parqueadero.model.enums.TipoDocumento;
import io.github.jmateus04.parqueadero.model.enums.TipoPuesto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tarjetas de proximidad, parámetros, puestos, clientes y auditoría. */
class TarjetaYParametroTest {

	private static final OffsetDateTime AHORA = OffsetDateTime.parse("2026-12-03T10:00:00-05:00");

	private final Cliente cliente = new Cliente(TipoDocumento.CC, "1000000000", "Ana", "Pérez", null, null, AHORA);

	@Test
	void reponerUnaTarjetaMarcaLaAnteriorComoPerdida() {
		TarjetaProximidad original = new TarjetaProximidad("SPH-0001", cliente, AHORA.minusMonths(3));

		TarjetaProximidad nueva = original.reponer("SPH-0002", AHORA);

		assertEquals(EstadoTarjeta.PERDIDA, original.getEstado());
		assertFalse(original.estaActiva());
		assertTrue(nueva.estaActiva());
		assertEquals(original, nueva.getReemplazaA());
		assertEquals("SPH-0002", nueva.getSerial());
		assertEquals(cliente, nueva.getCliente());
		assertEquals(AHORA, nueva.getEmitidaEn());
		assertThrows(IllegalStateException.class, () -> original.reponer("SPH-0003", AHORA));
	}

	@Test
	void laReposicionSeCobra() {
		TarjetaProximidad nueva = new TarjetaProximidad("SPH-0001", cliente, AHORA.minusDays(1)).reponer("SPH-0002", AHORA);

		Pago pago = Pago.deReposicionTarjeta(nueva, new BigDecimal("20000"), MedioPago.TARJETA_CREDITO,
				Franquicia.VISA, "APR-991", null, AHORA);

		assertEquals(ConceptoPago.REPOSICION_TARJETA, pago.getConcepto());
		assertEquals(nueva, pago.getTarjeta());
		assertEquals(new BigDecimal("20000.00"), pago.getValorTotal());
		assertEquals(Franquicia.VISA, pago.getFranquicia());
		assertEquals("APR-991", pago.getReferencia());
		assertEquals(MedioPago.TARJETA_CREDITO, pago.getMedio());
		assertEquals(AHORA, pago.getFecha());
		assertNull(pago.getEstadia());
		assertNull(pago.getMensualidad());
	}

	@Test
	void unaTarjetaDesactivadaNoEstaActiva() {
		TarjetaProximidad tarjeta = new TarjetaProximidad("SPH-0005", cliente, AHORA);
		tarjeta.desactivar();
		assertEquals(EstadoTarjeta.INACTIVA, tarjeta.getEstado());
	}

	@Test
	void actualizarUnParametroDevuelveElValorAnterior() {
		Parametro parametro = new Parametro();
		Usuario admin = new Usuario("admin", "Administrador", "admin@sophys.co", "$2a$10$hash", Rol.ADMIN, AHORA);

		parametro.actualizar(new BigDecimal("15"), admin, AHORA.minusDays(1));
		BigDecimal anterior = parametro.actualizar(new BigDecimal("12"), admin, AHORA);

		assertEquals(new BigDecimal("15"), anterior);
		assertEquals(new BigDecimal("12"), parametro.getValor());
		assertEquals(admin, parametro.getUsuario());
		assertEquals(AHORA, parametro.getActualizadoEn());
		assertThrows(IllegalArgumentException.class, () -> parametro.actualizar(new BigDecimal("-1"), admin, AHORA));
	}

	@Test
	void unPuestoOcupadoNoSaleDeServicio() {
		Puesto puesto = new Puesto("D-01", TipoPuesto.DESCUBIERTO);
		assertTrue(puesto.estaLibre());
		assertEquals("D-01", puesto.getCodigo());
		assertEquals(TipoPuesto.DESCUBIERTO, puesto.getTipo());

		puesto.ocupar();
		assertThrows(IllegalStateException.class, puesto::sacarDeServicio);

		puesto.liberar();
		puesto.sacarDeServicio();
		assertEquals(EstadoPuesto.FUERA_DE_SERVICIO, puesto.getEstado());
		assertThrows(IllegalStateException.class, puesto::ocupar);
	}

	@Test
	void elClienteActualizaSuContacto() {
		cliente.actualizarContacto("ana@correo.co", "3001234567");

		assertEquals("Ana Pérez", cliente.getNombreCompleto());
		assertEquals("ana@correo.co", cliente.getCorreo());
		assertEquals("3001234567", cliente.getTelefono());
		assertEquals(TipoDocumento.CC, cliente.getTipoDocumento());
		assertEquals("1000000000", cliente.getDocumento());
		assertEquals("Ana", cliente.getNombres());
		assertEquals("Pérez", cliente.getApellidos());
		assertEquals(AHORA, cliente.getCreadoEn());
	}

	@Test
	void unVehiculoPuedeAsignarseAUnCliente() {
		Vehiculo vehiculo = new Vehiculo("ABC123", null, AHORA);
		vehiculo.asignarCliente(cliente);

		assertEquals(cliente, vehiculo.getCliente());
		assertEquals("ABC123", vehiculo.getPlaca());
		assertEquals(AHORA, vehiculo.getCreadoEn());
	}

	@Test
	void laAuditoriaGuardaQuienQueYCuando() {
		Usuario operador = new Usuario("op1", "Operador", "op1@sophys.co", "$2a$10$hash", Rol.OPERADOR, AHORA);

		Auditoria evento = new Auditoria(operador, "ENTRADA", "estadia", "15", "{\"placa\":\"ABC123\"}", AHORA);

		assertEquals(operador, evento.getUsuario());
		assertEquals("ENTRADA", evento.getAccion());
		assertEquals("estadia", evento.getEntidad());
		assertEquals("15", evento.getIdEntidad());
		assertEquals("{\"placa\":\"ABC123\"}", evento.getDetalle());
		assertEquals(AHORA, evento.getFecha());
	}

	@Test
	void unUsuarioDesactivadoNoPuedeEntrar() {
		Usuario operador = new Usuario("op2", "Operador Dos", "op2@sophys.co", "$2a$10$viejo", Rol.OPERADOR, AHORA);

		operador.cambiarPasswordHash("$2a$10$nuevo");
		operador.desactivar();

		assertEquals("$2a$10$nuevo", operador.getPasswordHash());
		assertFalse(operador.isActivo());
		assertFalse(operador.puedeIniciarSesion());
		assertEquals("op2", operador.getUsername());
		assertEquals("Operador Dos", operador.getNombre());
		assertEquals("op2@sophys.co", operador.getCorreo());
		assertEquals(Rol.OPERADOR, operador.getRol());
		assertEquals(AHORA, operador.getCreadoEn());
	}
}
