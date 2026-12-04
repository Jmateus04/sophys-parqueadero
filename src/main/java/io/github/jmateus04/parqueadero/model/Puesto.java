package io.github.jmateus04.parqueadero.model;

import io.github.jmateus04.parqueadero.model.enums.EstadoPuesto;
import io.github.jmateus04.parqueadero.model.enums.TipoPuesto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Uno de los 106 puestos del parqueadero (84 cubiertos y 22 descubiertos).
 * Los puestos se crean en la migración V2; la aplicación solo cambia su estado.
 */
@Entity
@Table(name = "puesto")
public class Puesto {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_puesto")
	private Integer idPuesto;

	/** C-01 a C-84 para cubiertos, D-01 a D-22 para descubiertos. */
	@Column(name = "codigo", nullable = false, unique = true)
	private String codigo;

	@Enumerated(EnumType.STRING)
	@Column(name = "tipo", nullable = false)
	private TipoPuesto tipo;

	@Enumerated(EnumType.STRING)
	@Column(name = "estado", nullable = false)
	private EstadoPuesto estado = EstadoPuesto.LIBRE;

	protected Puesto() {
		// Requerido por JPA
	}

	public Puesto(String codigo, TipoPuesto tipo) {
		this.codigo = codigo;
		this.tipo = tipo;
	}

	/**
	 * Marca el puesto como ocupado al registrar una entrada.
	 *
	 * @throws IllegalStateException si el puesto no está libre
	 */
	public void ocupar() {
		if (estado != EstadoPuesto.LIBRE) {
			throw new IllegalStateException("El puesto " + codigo + " no está libre: " + estado);
		}
		estado = EstadoPuesto.OCUPADO;
	}

	/** Libera el puesto al registrar la salida del vehículo. */
	public void liberar() {
		estado = EstadoPuesto.LIBRE;
	}

	/**
	 * Saca el puesto de servicio, por ejemplo por mantenimiento.
	 *
	 * @throws IllegalStateException si hay un vehículo en el puesto
	 */
	public void sacarDeServicio() {
		if (estado == EstadoPuesto.OCUPADO) {
			throw new IllegalStateException("El puesto " + codigo + " está ocupado");
		}
		estado = EstadoPuesto.FUERA_DE_SERVICIO;
	}

	public boolean estaLibre() {
		return estado == EstadoPuesto.LIBRE;
	}

	public Integer getIdPuesto() { return idPuesto; }
	public String getCodigo() { return codigo; }
	public TipoPuesto getTipo() { return tipo; }
	public EstadoPuesto getEstado() { return estado; }
}
