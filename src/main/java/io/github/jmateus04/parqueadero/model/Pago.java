package io.github.jmateus04.parqueadero.model;

import io.github.jmateus04.parqueadero.model.enums.ConceptoPago;
import io.github.jmateus04.parqueadero.model.enums.Franquicia;
import io.github.jmateus04.parqueadero.model.enums.MedioPago;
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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;

/**
 * Cobro registrado en la caseta: de una estadía, de una mensualidad o de la
 * reposición de una tarjeta.
 *
 * <p>El sistema no cobra en línea: el operador recibe el pago (efectivo, datáfono o
 * transferencia) y lo registra aquí con su referencia. Los objetos se crean con los
 * métodos de fábrica ({@link #deEstadia}, {@link #deMensualidad}, {@link #deReposicionTarjeta}),
 * que garantizan que el pago apunte a lo que cobra y que siempre cuadre.
 */
@Entity
@Table(name = "pago")
public class Pago {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_pago")
	private Integer idPago;

	@Enumerated(EnumType.STRING)
	@Column(name = "concepto", nullable = false)
	private ConceptoPago concepto;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_estadia")
	private Estadia estadia;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_mensualidad")
	private Mensualidad mensualidad;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_tarjeta")
	private TarjetaProximidad tarjeta;

	@Enumerated(EnumType.STRING)
	@Column(name = "medio", nullable = false)
	private MedioPago medio;

	@Enumerated(EnumType.STRING)
	@Column(name = "franquicia")
	private Franquicia franquicia;

	@Column(name = "valor_base", nullable = false)
	private BigDecimal valorBase;

	@Column(name = "descuento", nullable = false)
	private BigDecimal descuento;

	@Column(name = "valor_total", nullable = false)
	private BigDecimal valorTotal;

	/** Número de aprobación del datáfono o de la transferencia. */
	@Column(name = "referencia")
	private String referencia;

	@Column(name = "fecha", nullable = false)
	private OffsetDateTime fecha;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_usuario")
	private Usuario usuario;

	protected Pago() {
		// Requerido por JPA
	}

	private Pago(ConceptoPago concepto, MedioPago medio, Franquicia franquicia, BigDecimal valorBase,
				 BigDecimal descuento, String referencia, Usuario usuario, OffsetDateTime fecha) {
		if ((medio == MedioPago.TARJETA_CREDITO) != (franquicia != null)) {
			throw new IllegalArgumentException("La franquicia se indica solo cuando se paga con tarjeta de crédito");
		}
		if (valorBase.signum() < 0 || descuento.signum() < 0 || descuento.compareTo(valorBase) > 0) {
			throw new IllegalArgumentException("El descuento debe estar entre cero y el valor base");
		}
		this.concepto = concepto;
		this.medio = medio;
		this.franquicia = franquicia;
		this.valorBase = valorBase.setScale(2, RoundingMode.HALF_UP);
		this.descuento = descuento.setScale(2, RoundingMode.HALF_UP);
		this.valorTotal = this.valorBase.subtract(this.descuento);
		this.referencia = referencia;
		this.usuario = usuario;
		this.fecha = fecha;
	}

	/** Pago de una estadía ya cerrada. Las estadías no tienen descuento. */
	public static Pago deEstadia(Estadia estadia, MedioPago medio, Franquicia franquicia,
								 String referencia, Usuario usuario, OffsetDateTime fecha) {
		if (estadia.estaAbierta()) {
			throw new IllegalStateException("Primero se registra la salida y después el pago");
		}
		Pago pago = new Pago(ConceptoPago.ESTADIA, medio, franquicia, estadia.getValor(),
				BigDecimal.ZERO, referencia, usuario, fecha);
		pago.estadia = estadia;
		return pago;
	}

	/** Pago de una mensualidad, con el descuento que ya se calculó en ella. */
	public static Pago deMensualidad(Mensualidad mensualidad, MedioPago medio, Franquicia franquicia,
									 String referencia, Usuario usuario, OffsetDateTime fecha) {
		BigDecimal descuento = mensualidad.getValorBase().subtract(mensualidad.getValorTotal());
		Pago pago = new Pago(ConceptoPago.MENSUALIDAD, medio, franquicia, mensualidad.getValorBase(),
				descuento, referencia, usuario, fecha);
		pago.mensualidad = mensualidad;
		return pago;
	}

	/** Cobro por reponer una tarjeta perdida. */
	public static Pago deReposicionTarjeta(TarjetaProximidad tarjetaNueva, BigDecimal valor, MedioPago medio,
										   Franquicia franquicia, String referencia, Usuario usuario,
										   OffsetDateTime fecha) {
		Pago pago = new Pago(ConceptoPago.REPOSICION_TARJETA, medio, franquicia, valor,
				BigDecimal.ZERO, referencia, usuario, fecha);
		pago.tarjeta = tarjetaNueva;
		return pago;
	}

	public Integer getIdPago() { return idPago; }
	public ConceptoPago getConcepto() { return concepto; }
	public Estadia getEstadia() { return estadia; }
	public Mensualidad getMensualidad() { return mensualidad; }
	public TarjetaProximidad getTarjeta() { return tarjeta; }
	public MedioPago getMedio() { return medio; }
	public Franquicia getFranquicia() { return franquicia; }
	public BigDecimal getValorBase() { return valorBase; }
	public BigDecimal getDescuento() { return descuento; }
	public BigDecimal getValorTotal() { return valorTotal; }
	public String getReferencia() { return referencia; }
	public OffsetDateTime getFecha() { return fecha; }
	public Usuario getUsuario() { return usuario; }
}
