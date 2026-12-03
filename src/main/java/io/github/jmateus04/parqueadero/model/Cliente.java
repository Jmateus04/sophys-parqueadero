package io.github.jmateus04.parqueadero.model;

import io.github.jmateus04.parqueadero.model.enums.TipoDocumento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

/** Cliente frecuente o con mensualidad. Los visitantes ocasionales no se registran como clientes. */
@Entity
@Table(name = "cliente")
public class Cliente {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_cliente")
	private Integer idCliente;

	@Enumerated(EnumType.STRING)
	@Column(name = "tipo_documento", nullable = false)
	private TipoDocumento tipoDocumento;

	@Column(name = "documento", nullable = false)
	private String documento;

	@Column(name = "nombres", nullable = false)
	private String nombres;

	@Column(name = "apellidos", nullable = false)
	private String apellidos;

	@Column(name = "correo")
	private String correo;

	@Column(name = "telefono")
	private String telefono;

	@Column(name = "creado_en", nullable = false)
	private OffsetDateTime creadoEn;

	protected Cliente() {
		// Requerido por JPA
	}

	public Cliente(TipoDocumento tipoDocumento, String documento, String nombres, String apellidos,
				   String correo, String telefono, OffsetDateTime creadoEn) {
		this.tipoDocumento = tipoDocumento;
		this.documento = documento;
		this.nombres = nombres;
		this.apellidos = apellidos;
		this.correo = correo;
		this.telefono = telefono;
		this.creadoEn = creadoEn;
	}

	public void actualizarContacto(String correo, String telefono) {
		this.correo = correo;
		this.telefono = telefono;
	}

	public String getNombreCompleto() {
		return nombres + " " + apellidos;
	}

	public Integer getIdCliente() { return idCliente; }
	public TipoDocumento getTipoDocumento() { return tipoDocumento; }
	public String getDocumento() { return documento; }
	public String getNombres() { return nombres; }
	public String getApellidos() { return apellidos; }
	public String getCorreo() { return correo; }
	public String getTelefono() { return telefono; }
	public OffsetDateTime getCreadoEn() { return creadoEn; }
}
