package io.github.jmateus04.parqueadero.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Vehículo identificado por su placa. Puede pertenecer a un cliente o ser de un
 * visitante ocasional (sin cliente).
 */
@Entity
@Table(name = "vehiculo")
public class Vehiculo {

	/** Placa colombiana: ABC123 (carro) o ABC12D (moto). Igual al CHECK {@code ck_vehiculo_placa}. */
	public static final Pattern FORMATO_PLACA = Pattern.compile("^[A-Z]{3}[0-9]{2}[0-9A-Z]$");

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_vehiculo")
	private Integer idVehiculo;

	@Column(name = "placa", nullable = false, unique = true)
	private String placa;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_cliente")
	private Cliente cliente;

	@Column(name = "creado_en", nullable = false)
	private OffsetDateTime creadoEn;

	protected Vehiculo() {
		// Requerido por JPA
	}

	/**
	 * @param placa se normaliza a mayúsculas y sin espacios ni guiones ("abc-123" queda "ABC123")
	 * @param cliente {@code null} si es un visitante ocasional
	 * @throws IllegalArgumentException si la placa no tiene formato colombiano
	 */
	public Vehiculo(String placa, Cliente cliente, OffsetDateTime creadoEn) {
		this.placa = normalizarPlaca(placa);
		this.cliente = cliente;
		this.creadoEn = creadoEn;
	}

	/** Deja la placa en el formato en que se guarda y valida que sea colombiana. */
	public static String normalizarPlaca(String placa) {
		if (placa == null) {
			throw new IllegalArgumentException("La placa es obligatoria");
		}
		String normalizada = placa.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
		if (!FORMATO_PLACA.matcher(normalizada).matches()) {
			throw new IllegalArgumentException("Placa inválida: " + placa);
		}
		return normalizada;
	}

	public void asignarCliente(Cliente cliente) {
		this.cliente = cliente;
	}

	public Integer getIdVehiculo() { return idVehiculo; }
	public String getPlaca() { return placa; }
	public Cliente getCliente() { return cliente; }
	public OffsetDateTime getCreadoEn() { return creadoEn; }
}
