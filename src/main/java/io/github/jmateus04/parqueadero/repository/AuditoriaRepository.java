package io.github.jmateus04.parqueadero.repository;

import io.github.jmateus04.parqueadero.model.Auditoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {

	/** Últimos eventos primero, paginados. */
	Page<Auditoria> findAllByOrderByFechaDesc(Pageable pageable);
}
