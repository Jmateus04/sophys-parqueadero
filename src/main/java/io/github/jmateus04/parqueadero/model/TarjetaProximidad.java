package io.github.jmateus04.parqueadero.model;

import io.github.jmateus04.parqueadero.model.enums.EstadoTarjeta;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

/**
 * Tarjeta de proximidad de un cliente frecuente, con serial único.
 *
 * <p>Si el cliente la pierde, se marca como {@code PERDIDA} y se emite una nueva que
 * apunta a la anterior ({@code reemplaza_a}). La reposición se cobra con el
 * parámetro {@code VALOR_REPOSICION_TARJETA}.
 */
@Entity
@Table(name = "tarjeta_proximidad")
public class TarjetaProximidad {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_tarjeta")
	private Integer idTarjeta;

	@Column(name = "serial", nullable = false, unique = true)
	private String serial;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "id_cliente", nullable = false)
	private Cliente cliente;

	@Enumerated(EnumType.STRING)
	@Column(name = "estado", nullable = false)
	private EstadoTarjeta estado = EstadoTarjeta.ACTIVA;

	@Column(name = "emitida_en", nullable = false)
	private OffsetDateTime emitidaEn;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "reemplaza_a")
	private TarjetaProximidad reemplazaA;

	protected TarjetaProximidad() {
		// Requerido por JPA
	}

	public TarjetaProximidad(String serial, Cliente cliente, OffsetDateTime emitidaEn) {
		this.serial = serial;
		this.cliente = cliente;
		this.emitidaEn = emitidaEn;
	}

	/**
	 * Marca esta tarjeta como perdida y devuelve la de reemplazo, ligada a esta.
	 *
	 * @throws IllegalStateException si la tarjeta no está activa
	 */
	public TarjetaProximidad reponer(String nuevoSerial, OffsetDateTime ahora) {
		if (estado != EstadoTarjeta.ACTIVA) {
			throw new IllegalStateException("Solo se puede reponer una tarjeta activa");
		}
		this.estado = EstadoTarjeta.PERDIDA;
		TarjetaProximidad nueva = new TarjetaProximidad(nuevoSerial, cliente, ahora);
		nueva.reemplazaA = this;
		return nueva;
	}

	public void desactivar() {
		this.estado = EstadoTarjeta.INACTIVA;
	}

	public boolean estaActiva() {
		return estado == EstadoTarjeta.ACTIVA;
	}

	public Integer getIdTarjeta() { return idTarjeta; }
	public String getSerial() { return serial; }
	public Cliente getCliente() { return cliente; }
	public EstadoTarjeta getEstado() { return estado; }
	public OffsetDateTime getEmitidaEn() { return emitidaEn; }
	public TarjetaProximidad getReemplazaA() { return reemplazaA; }
}
