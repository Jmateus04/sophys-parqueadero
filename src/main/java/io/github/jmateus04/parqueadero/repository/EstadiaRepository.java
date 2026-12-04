package io.github.jmateus04.parqueadero.repository;

import io.github.jmateus04.parqueadero.model.Estadia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface EstadiaRepository extends JpaRepository<Estadia, Integer> {

	/** La estadía abierta de un vehículo, si está adentro. */
	Optional<Estadia> findByVehiculoPlacaAndSalidaIsNull(String placa);

	/** Vehículos que están adentro ahora mismo. */
	List<Estadia> findBySalidaIsNullOrderByEntradaAsc();

	/** Estadías cerradas en un rango, para los reportes. */
	List<Estadia> findBySalidaBetweenOrderBySalidaAsc(OffsetDateTime desde, OffsetDateTime hasta);
}
