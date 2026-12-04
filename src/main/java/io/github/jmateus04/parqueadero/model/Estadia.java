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
import java.math.RoundingMode;
import java.time.Duration;
import java.time.OffsetDateTime;

/**
 * Paso de un vehículo por el parqueadero: desde la entrada hasta la salida.
 *
 * <p>Reglas de cobro:
 * <ul>
 *   <li>Se cobra con la tarifa vigente <b>al entrar</b>, aunque cambie mientras el carro está adentro.</li>
 *   <li>Toda fracción de minuto se cobra como minuto completo, con un mínimo de un minuto.</li>
 *   <li>Si el vehículo entró con una mensualidad activa, la estadía vale cero.</li>
 * </ul>
 *
 * <p>La base impide que un vehículo tenga dos estadías abiertas o que un puesto
 * tenga dos vehículos (índices {@code uq_estadia_vehiculo_abierta} y
 * {@code uq_estadia_puesto_abierta}).
 */
@Entity
@Table(name = "estadia")
public class Estadia {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_estadia")
	private Integer idEstadia;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "id_vehiculo", nullable = false)
	private Vehiculo vehiculo;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "id_puesto", nullable = false)
	private Puesto puesto;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "id_tarifa", nullable = false)
	private Tarifa tarifa;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_mensualidad")
	private Mensualidad mensualidad;

	@Column(name = "entrada", nullable = false)
	private OffsetDateTime entrada;

	@Column(name = "salida")
	private OffsetDateTime salida;

	@Column(name = "minutos")
	private Integer minutos;

	@Column(name = "valor")
	private BigDecimal valor;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_usuario_entrada")
	private Usuario usuarioEntrada;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_usuario_salida")
	private Usuario usuarioSalida;

	protected Estadia() {
		// Requerido por JPA
	}

	/**
	 * Registra la entrada y ocupa el puesto.
	 *
	 * @param mensualidad la mensualidad activa del vehículo, o {@code null} si paga por minutos
	 * @throws IllegalArgumentException si la tarifa no está vigente
	 * @throws IllegalStateException si el puesto no está libre
	 */
	public Estadia(Vehiculo vehiculo, Puesto puesto, Tarifa tarifa, Mensualidad mensualidad,
				   Usuario usuarioEntrada, OffsetDateTime entrada) {
		if (!tarifa.estaVigente()) {
			throw new IllegalArgumentException("La entrada debe registrarse con la tarifa vigente");
		}
		puesto.ocupar();
		this.vehiculo = vehiculo;
		this.puesto = puesto;
		this.tarifa = tarifa;
		this.mensualidad = mensualidad;
		this.usuarioEntrada = usuarioEntrada;
		this.entrada = entrada;
	}

	/**
	 * Registra la salida: calcula minutos y valor, y libera el puesto.
	 *
	 * @throws IllegalStateException si la estadía ya estaba cerrada
	 * @throws IllegalArgumentException si la salida es anterior a la entrada
	 */
	public void cerrar(OffsetDateTime horaSalida, Usuario usuarioSalida) {
		if (salida != null) {
			throw new IllegalStateException("La estadía ya está cerrada");
		}
		if (horaSalida.isBefore(entrada)) {
			throw new IllegalArgumentException("La salida no puede ser anterior a la entrada");
		}
		this.minutos = minutosCobrables(entrada, horaSalida);
		this.valor = mensualidad != null
				? BigDecimal.ZERO.setScale(2)
				: tarifa.getValorMinuto().multiply(BigDecimal.valueOf(minutos)).setScale(2, RoundingMode.HALF_UP);
		this.salida = horaSalida;
		this.usuarioSalida = usuarioSalida;
		puesto.liberar();
	}

	/** Minutos a cobrar: la fracción de minuto cuenta como minuto completo, con mínimo uno. */
	static int minutosCobrables(OffsetDateTime entrada, OffsetDateTime salida) {
		long segundos = Duration.between(entrada, salida).toSeconds();
		long minutosRedondeados = (segundos + 59) / 60;
		return (int) Math.max(1, minutosRedondeados);
	}

	public boolean estaAbierta() {
		return salida == null;
	}

	public Integer getIdEstadia() { return idEstadia; }
	public Vehiculo getVehiculo() { return vehiculo; }
	public Puesto getPuesto() { return puesto; }
	public Tarifa getTarifa() { return tarifa; }
	public Mensualidad getMensualidad() { return mensualidad; }
	public OffsetDateTime getEntrada() { return entrada; }
	public OffsetDateTime getSalida() { return salida; }
	public Integer getMinutos() { return minutos; }
	public BigDecimal getValor() { return valor; }
	public Usuario getUsuarioEntrada() { return usuarioEntrada; }
	public Usuario getUsuarioSalida() { return usuarioSalida; }
}
