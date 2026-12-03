package io.github.jmateus04.parqueadero.repository;

import io.github.jmateus04.parqueadero.model.Puesto;
import io.github.jmateus04.parqueadero.model.enums.EstadoPuesto;
import io.github.jmateus04.parqueadero.model.enums.TipoPuesto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PuestoRepository extends JpaRepository<Puesto, Integer> {

	Optional<Puesto> findByCodigo(String codigo);

	/** Primer puesto libre de un tipo, en orden de código (C-01, C-02...). */
	Optional<Puesto> findFirstByTipoAndEstadoOrderByCodigoAsc(TipoPuesto tipo, EstadoPuesto estado);

	List<Puesto> findAllByOrderByCodigoAsc();

	long countByTipoAndEstado(TipoPuesto tipo, EstadoPuesto estado);
}
