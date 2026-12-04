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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

/**
 * Registro de trazabilidad: quién hizo qué operación, sobre qué y cuándo.
 * Solo se inserta; nunca se modifica ni se borra.
 */
@Entity
@Table(name = "auditoria")
public class Auditoria {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_auditoria")
	private Long idAuditoria;

	@Column(name = "fecha", nullable = false)
	private OffsetDateTime fecha;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_usuario")
	private Usuario usuario;

	/** Por ejemplo: ENTRADA, SALIDA, CAMBIO_TARIFA, LOGIN_FALLIDO. */
	@Column(name = "accion", nullable = false)
	private String accion;

	@Column(name = "entidad", nullable = false)
	private String entidad;

	@Column(name = "id_entidad")
	private String idEntidad;

	/** Detalle en JSON (columna JSONB). */
	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "detalle")
	private String detalle;

	protected Auditoria() {
		// Requerido por JPA
	}

	public Auditoria(Usuario usuario, String accion, String entidad, String idEntidad, String detalleJson,
					 OffsetDateTime fecha) {
		this.usuario = usuario;
		this.accion = accion;
		this.entidad = entidad;
		this.idEntidad = idEntidad;
		this.detalle = detalleJson;
		this.fecha = fecha;
	}

	public Long getIdAuditoria() { return idAuditoria; }
	public OffsetDateTime getFecha() { return fecha; }
	public Usuario getUsuario() { return usuario; }
	public String getAccion() { return accion; }
	public String getEntidad() { return entidad; }
	public String getIdEntidad() { return idEntidad; }
	public String getDetalle() { return detalle; }
}
