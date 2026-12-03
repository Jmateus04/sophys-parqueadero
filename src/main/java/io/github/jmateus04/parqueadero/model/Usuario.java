package io.github.jmateus04.parqueadero.model;

import io.github.jmateus04.parqueadero.model.enums.Rol;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

/**
 * Persona que opera el sistema: un administrador o un operador de caseta.
 *
 * <p>Regla del enunciado: la cuenta se bloquea al tercer intento fallido de inicio
 * de sesión, excepto la del administrador, para que siempre exista alguien capaz de
 * desbloquear a los demás. La base de datos refuerza la regla con el CHECK
 * {@code ck_usuario_admin_no_bloqueado}.
 */
@Entity
@Table(name = "usuario")
public class Usuario {

	/** Intentos fallidos con los que se bloquea la cuenta de un operador. */
	public static final short MAX_INTENTOS_FALLIDOS = 3;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_usuario")
	private Integer idUsuario;

	@Column(name = "username", nullable = false, unique = true)
	private String username;

	@Column(name = "nombre", nullable = false)
	private String nombre;

	@Column(name = "correo", nullable = false, unique = true)
	private String correo;

	@Column(name = "password_hash", nullable = false)
	private String passwordHash;

	@Enumerated(EnumType.STRING)
	@Column(name = "rol", nullable = false)
	private Rol rol;

	@Column(name = "intentos_fallidos", nullable = false)
	private short intentosFallidos;

	@Column(name = "bloqueado", nullable = false)
	private boolean bloqueado;

	@Column(name = "activo", nullable = false)
	private boolean activo = true;

	@Column(name = "ultimo_acceso")
	private OffsetDateTime ultimoAcceso;

	@Column(name = "creado_en", nullable = false)
	private OffsetDateTime creadoEn;

	protected Usuario() {
		// Requerido por JPA
	}

	/**
	 * @param passwordHash la contraseña ya cifrada con bcrypt; esta clase nunca ve la contraseña en claro
	 */
	public Usuario(String username, String nombre, String correo, String passwordHash, Rol rol, OffsetDateTime creadoEn) {
		this.username = username;
		this.nombre = nombre;
		this.correo = correo;
		this.passwordHash = passwordHash;
		this.rol = rol;
		this.creadoEn = creadoEn;
	}

	/**
	 * Registra un intento fallido. Al llegar a {@link #MAX_INTENTOS_FALLIDOS} bloquea la
	 * cuenta, salvo que sea de un administrador.
	 */
	public void registrarIntentoFallido() {
		if (intentosFallidos < MAX_INTENTOS_FALLIDOS) {
			intentosFallidos++;
		}
		if (intentosFallidos >= MAX_INTENTOS_FALLIDOS && rol != Rol.ADMIN) {
			bloqueado = true;
		}
	}

	/** Inicio de sesión correcto: reinicia el contador de intentos y guarda la hora de acceso. */
	public void registrarAccesoExitoso(OffsetDateTime ahora) {
		intentosFallidos = 0;
		ultimoAcceso = ahora;
	}

	/** Lo hace un administrador sobre la cuenta bloqueada de un operador. */
	public void desbloquear() {
		bloqueado = false;
		intentosFallidos = 0;
	}

	public boolean puedeIniciarSesion() {
		return activo && !bloqueado;
	}

	public void cambiarPasswordHash(String nuevoHash) {
		this.passwordHash = nuevoHash;
	}

	public void desactivar() {
		this.activo = false;
	}

	public Integer getIdUsuario() { return idUsuario; }
	public String getUsername() { return username; }
	public String getNombre() { return nombre; }
	public String getCorreo() { return correo; }
	public String getPasswordHash() { return passwordHash; }
	public Rol getRol() { return rol; }
	public short getIntentosFallidos() { return intentosFallidos; }
	public boolean isBloqueado() { return bloqueado; }
	public boolean isActivo() { return activo; }
	public OffsetDateTime getUltimoAcceso() { return ultimoAcceso; }
	public OffsetDateTime getCreadoEn() { return creadoEn; }
}
