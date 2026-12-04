package io.github.jmateus04.parqueadero.repository;

import io.github.jmateus04.parqueadero.model.Cliente;
import io.github.jmateus04.parqueadero.model.enums.TipoDocumento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

	Optional<Cliente> findByTipoDocumentoAndDocumento(TipoDocumento tipoDocumento, String documento);
}
