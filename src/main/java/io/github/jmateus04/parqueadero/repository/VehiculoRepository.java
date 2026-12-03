package io.github.jmateus04.parqueadero.repository;

import io.github.jmateus04.parqueadero.model.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Integer> {

	/** La placa debe venir normalizada con {@link Vehiculo#normalizarPlaca(String)}. */
	Optional<Vehiculo> findByPlaca(String placa);

	List<Vehiculo> findByClienteIdCliente(Integer idCliente);
}
