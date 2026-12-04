package io.github.jmateus04.parqueadero.repository;

import io.github.jmateus04.parqueadero.model.TarjetaProximidad;
import io.github.jmateus04.parqueadero.model.enums.EstadoTarjeta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TarjetaProximidadRepository extends JpaRepository<TarjetaProximidad, Integer> {

	Optional<TarjetaProximidad> findBySerial(String serial);

	Optional<TarjetaProximidad> findByClienteIdClienteAndEstado(Integer idCliente, EstadoTarjeta estado);

	boolean existsBySerial(String serial);
}
