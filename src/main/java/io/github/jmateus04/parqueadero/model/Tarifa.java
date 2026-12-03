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

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Valor por minuto del parqueadero.
 *
 * <p>Una tarifa nunca se edita: para cambiar el precio se cierra la vigente con
 * {@link #cerrar(OffsetDateTime)} y se crea una nueva. Así queda el historial de
 * tarifas que pide el enunciado. La base garantiza que solo haya una vigente
 * (índice {@code uq_tarifa_vigente}).
 */
@Entity
@Table(name = "tarifa")
public class Tarifa {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_tarifa")
	private Integer idTarifa;

	@Column(name = "valor_minuto", nullable = false)
	private BigDecimal valorMinuto;

	@Column(name = "vigente_desde", nullable = false)
	private OffsetDateTime vigenteDesde;

	/** {@code null} mientras la tarifa está vigente. */
	@Column(name = "vigente_hasta")
	private OffsetDateTime vigenteHasta;

	/** Quién creó la tarifa; {@code null} para la tarifa inicial de la migración. */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_usuario")
	private Usuario usuario;

	protected Tarifa() {
		// Requerido por JPA
	}

	/**
	 * @throws IllegalArgumentException si el valor por minuto no es positivo
	 */
	public Tarifa(BigDecimal valorMinuto, Usuario usuario, OffsetDateTime vigenteDesde) {
		if (valorMinuto == null || valorMinuto.signum() <= 0) {
			throw new IllegalArgumentException("El valor por minuto debe ser mayor que cero");
		}
		this.valorMinuto = valorMinuto;
		this.usuario = usuario;
		this.vigenteDesde = vigenteDesde;
	}

	/**
	 * Cierra la tarifa cuando entra a regir una nueva.
	 *
	 * @throws IllegalStateException si ya estaba cerrada
	 * @throws IllegalArgumentException si la fecha de cierre no es posterior al inicio
	 */
	public void cerrar(OffsetDateTime hasta) {
		if (vigenteHasta != null) {
			throw new IllegalStateException("La tarifa ya está cerrada");
		}
		if (!hasta.isAfter(vigenteDesde)) {
			throw new IllegalArgumentException("La fecha de cierre debe ser posterior al inicio de la tarifa");
		}
		this.vigenteHasta = hasta;
	}

	public boolean estaVigente() {
		return vigenteHasta == null;
	}

	public Integer getIdTarifa() { return idTarifa; }
	public BigDecimal getValorMinuto() { return valorMinuto; }
	public OffsetDateTime getVigenteDesde() { return vigenteDesde; }
	public OffsetDateTime getVigenteHasta() { return vigenteHasta; }
	public Usuario getUsuario() { return usuario; }
}
