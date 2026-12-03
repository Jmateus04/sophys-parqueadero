package io.github.jmateus04.parqueadero.repository;

import io.github.jmateus04.parqueadero.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;

public interface PagoRepository extends JpaRepository<Pago, Integer> {

	/** Pagos de un rango de fechas, para los reportes y el cierre de caja. */
	List<Pago> findByFechaBetweenOrderByFechaAsc(OffsetDateTime desde, OffsetDateTime hasta);
}
