package io.github.jmateus04.parqueadero.repository;

import io.github.jmateus04.parqueadero.model.Tarifa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TarifaRepository extends JpaRepository<Tarifa, Integer> {

	/** La tarifa vigente: la única sin fecha de cierre. */
	Optional<Tarifa> findByVigenteHastaIsNull();

	/** Historial completo, de la más reciente a la más antigua. */
	List<Tarifa> findAllByOrderByVigenteDesdeDesc();
}
