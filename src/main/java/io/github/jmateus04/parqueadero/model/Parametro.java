package io.github.jmateus04.parqueadero.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Valor configurable del negocio, como un porcentaje de descuento o un costo.
 * Se cargan en la migración V2 y solo el administrador los cambia; cada cambio
 * dispara una alerta por correo (enunciado).
 */
@Entity
@Table(name = "parametro")
public class Parametro {

	public static final String DESCUENTO_MENSUAL_TARJETA_PCT = "DESCUENTO_MENSUAL_TARJETA_PCT";
	public static final String DESCUENTO_MENSUAL_EFECTIVO_1_PCT = "DESCUENTO_MENSUAL_EFECTIVO_1_PCT";
	public static final String DESCUENTO_MENSUAL_EFECTIVO_2_PCT = "DESCUENTO_MENSUAL_EFECTIVO_2_PCT";
	public static final String DESCUENTO_MENSUAL_EFECTIVO_3_MAS_PCT = "DESCUENTO_MENSUAL_EFECTIVO_3_MAS_PCT";
	public static final String VALOR_REPOSICION_TARJETA = "VALOR_REPOSICION_TARJETA";
	public static final String VALOR_MENSUALIDAD_BASE = "VALOR_MENSUALIDAD_BASE";

	@Id
	@Column(name = "clave")
	private String clave;

	@Column(name = "valor", nullable = false)
	private BigDecimal valor;

	@Column(name = "descripcion", nullable = false)
	private String descripcion;

	@Column(name = "actualizado_en", nullable = false)
	private OffsetDateTime actualizadoEn;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_usuario")
	private Usuario usuario;

	protected Parametro() {
		// Requerido por JPA
	}

	/**
	 * Cambia el valor y registra quién y cuándo.
	 *
	 * @return el valor anterior, para la auditoría y la alerta por correo
	 * @throws IllegalArgumentException si el valor es negativo
	 */
	public BigDecimal actualizar(BigDecimal nuevoValor, Usuario usuario, OffsetDateTime ahora) {
		if (nuevoValor == null || nuevoValor.signum() < 0) {
			throw new IllegalArgumentException("El valor de un parámetro no puede ser negativo");
		}
		BigDecimal anterior = this.valor;
		this.valor = nuevoValor;
		this.usuario = usuario;
		this.actualizadoEn = ahora;
		return anterior;
	}

	public String getClave() { return clave; }
	public BigDecimal getValor() { return valor; }
	public String getDescripcion() { return descripcion; }
	public OffsetDateTime getActualizadoEn() { return actualizadoEn; }
	public Usuario getUsuario() { return usuario; }
}
