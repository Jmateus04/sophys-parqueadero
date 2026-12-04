package io.github.jmateus04.parqueadero.repository;

import io.github.jmateus04.parqueadero.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

	Optional<Usuario> findByUsername(String username);

	boolean existsByCorreo(String correo);
}
