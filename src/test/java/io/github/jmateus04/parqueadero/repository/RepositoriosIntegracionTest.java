package io.github.jmateus04.parqueadero.repository;

import io.github.jmateus04.parqueadero.model.Estadia;
import io.github.jmateus04.parqueadero.model.Puesto;
import io.github.jmateus04.parqueadero.model.Tarifa;
import io.github.jmateus04.parqueadero.model.Vehiculo;
import io.github.jmateus04.parqueadero.model.enums.EstadoPuesto;
import io.github.jmateus04.parqueadero.model.enums.TipoPuesto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueba las entidades contra PostgreSQL real con las migraciones de Flyway.
 * Cada prueba corre en una transacción que se deshace al final: no deja datos.
 */
@SpringBootTest
@Transactional
class RepositoriosIntegracionTest {

	@Autowired
	private PuestoRepository puestoRepository;
	@Autowired
	private TarifaRepository tarifaRepository;
	@Autowired
	private VehiculoRepository vehiculoRepository;
	@Autowired
	private EstadiaRepository estadiaRepository;
	@Autowired
	private ParametroRepository parametroRepository;

	@Test
	void laMigracionCreaLos106Puestos() {
		assertEquals(106, puestoRepository.count());
		assertTrue(puestoRepository.findByCodigo("C-84").isPresent());
		assertTrue(puestoRepository.findByCodigo("D-22").isPresent());
	}

	@Test
	void hayUnaTarifaVigenteYLosParametrosDelEnunciado() {
		assertTrue(tarifaRepository.findByVigenteHastaIsNull().isPresent());
		assertEquals(6, parametroRepository.count());
	}

	@Test
	void registraUnaEntradaYLaEncuentraPorPlaca() {
		Estadia estadia = registrarEntrada("TST123", TipoPuesto.CUBIERTO);

		assertTrue(estadiaRepository.findByVehiculoPlacaAndSalidaIsNull("TST123").isPresent());
		assertEquals(EstadoPuesto.OCUPADO, estadia.getPuesto().getEstado());
	}

	@Test
	void laBaseImpideQueUnVehiculoEntreDosVeces() {
		Estadia primera = registrarEntrada("TST456", TipoPuesto.CUBIERTO);
		Tarifa tarifa = tarifaRepository.findByVigenteHastaIsNull().orElseThrow();
		Puesto otroPuesto = puestoRepository
				.findFirstByTipoAndEstadoOrderByCodigoAsc(TipoPuesto.DESCUBIERTO, EstadoPuesto.LIBRE).orElseThrow();

		Estadia duplicada = new Estadia(primera.getVehiculo(), otroPuesto, tarifa, null, null, OffsetDateTime.now());

		assertThrows(DataIntegrityViolationException.class, () -> estadiaRepository.saveAndFlush(duplicada));
	}

	private Estadia registrarEntrada(String placa, TipoPuesto tipo) {
		Vehiculo vehiculo = vehiculoRepository.save(new Vehiculo(placa, null, OffsetDateTime.now()));
		Puesto puesto = puestoRepository.findFirstByTipoAndEstadoOrderByCodigoAsc(tipo, EstadoPuesto.LIBRE).orElseThrow();
		Tarifa tarifa = tarifaRepository.findByVigenteHastaIsNull().orElseThrow();
		return estadiaRepository.saveAndFlush(new Estadia(vehiculo, puesto, tarifa, null, null, OffsetDateTime.now()));
	}
}
