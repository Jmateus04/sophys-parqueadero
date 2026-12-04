package io.github.jmateus04.parqueadero.repository;

import io.github.jmateus04.parqueadero.model.Mensualidad;
import io.github.jmateus04.parqueadero.model.enums.EstadoMensualidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MensualidadRepository extends JpaRepository<Mensualidad, Integer> {

	/** Mensualidad activa que cubre un vehículo en una fecha dada. */
	@Query("""
			select m from Mensualidad m join m.vehiculos v
			where v.idVehiculo = :idVehiculo
			  and m.estado = io.github.jmateus04.parqueadero.model.enums.EstadoMensualidad.ACTIVA
			  and :fecha between m.fechaInicio and m.fechaFin
			""")
	Optional<Mensualidad> findActivaParaVehiculo(@Param("idVehiculo") Integer idVehiculo,
												 @Param("fecha") LocalDate fecha);

	List<Mensualidad> findByClienteIdClienteOrderByFechaInicioDesc(Integer idCliente);

	/** Mensualidades que ya terminaron pero siguen marcadas como activas. */
	List<Mensualidad> findByEstadoAndFechaFinBefore(EstadoMensualidad estado, LocalDate fecha);
}
