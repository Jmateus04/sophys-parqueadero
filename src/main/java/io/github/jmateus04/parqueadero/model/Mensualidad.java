package io.github.jmateus04.parqueadero.model;

import io.github.jmateus04.parqueadero.model.enums.EstadoMensualidad;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Plan mensual de un cliente para uno o varios vehículos. Mientras está activa,
 * las estadías de esos vehículos no se cobran.
 *
 * <p>El porcentaje de descuento lo calcula la capa de servicio según el medio de
 * pago y la cantidad de vehículos (reglas en la tabla {@code parametro}); esta
 * clase lo aplica y guarda el resultado.
 */
@Entity
@Table(name = "mensualidad")
public class Mensualidad {

	private static final BigDecimal CIEN = BigDecimal.valueOf(100);

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_mensualidad")
	private Integer idMensualidad;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "id_cliente", nullable = false)
	private Cliente cliente;

	@Column(name = "fecha_inicio", nullable = false)
	private LocalDate fechaInicio;

	@Column(name = "fecha_fin", nullable = false)
	private LocalDate fechaFin;

	@Column(name = "valor_base", nullable = false)
	private BigDecimal valorBase;

	@Column(name = "descuento_pct", nullable = false)
	private BigDecimal descuentoPct;

	@Column(name = "valor_total", nullable = false)
	private BigDecimal valorTotal;

	@Enumerated(EnumType.STRING)
	@Column(name = "estado", nullable = false)
	private EstadoMensualidad estado = EstadoMensualidad.ACTIVA;

	@Column(name = "creado_en", nullable = false)
	private OffsetDateTime creadoEn;

	@ManyToMany
	@JoinTable(name = "mensualidad_vehiculo",
			joinColumns = @JoinColumn(name = "id_mensualidad"),
			inverseJoinColumns = @JoinColumn(name = "id_vehiculo"))
	private Set<Vehiculo> vehiculos = new HashSet<>();

	protected Mensualidad() {
		// Requerido por JPA
	}

	/**
	 * @param valorBase valor antes de descuento (ya multiplicado por la cantidad de vehículos)
	 * @param descuentoPct porcentaje entre 0 y 100
	 * @throws IllegalArgumentException si las fechas, los valores o los vehículos no son válidos
	 */
	public Mensualidad(Cliente cliente, Set<Vehiculo> vehiculos, LocalDate fechaInicio, LocalDate fechaFin,
					   BigDecimal valorBase, BigDecimal descuentoPct, OffsetDateTime creadoEn) {
		if (vehiculos == null || vehiculos.isEmpty()) {
			throw new IllegalArgumentException("La mensualidad debe cubrir al menos un vehículo");
		}
		if (!fechaFin.isAfter(fechaInicio)) {
			throw new IllegalArgumentException("La fecha de fin debe ser posterior a la de inicio");
		}
		if (valorBase.signum() <= 0) {
			throw new IllegalArgumentException("El valor base debe ser mayor que cero");
		}
		if (descuentoPct.signum() < 0 || descuentoPct.compareTo(CIEN) > 0) {
			throw new IllegalArgumentException("El descuento debe estar entre 0 y 100");
		}
		this.cliente = cliente;
		this.vehiculos = new HashSet<>(vehiculos);
		this.fechaInicio = fechaInicio;
		this.fechaFin = fechaFin;
		this.valorBase = valorBase;
		this.descuentoPct = descuentoPct;
		this.valorTotal = calcularTotal(valorBase, descuentoPct);
		this.creadoEn = creadoEn;
	}

	/** total = base - base * pct / 100, redondeado a centavos. */
	static BigDecimal calcularTotal(BigDecimal valorBase, BigDecimal descuentoPct) {
		BigDecimal descuento = valorBase.multiply(descuentoPct).divide(CIEN, 2, RoundingMode.HALF_UP);
		return valorBase.subtract(descuento).setScale(2, RoundingMode.HALF_UP);
	}

	/** Activa y con la fecha dentro del periodo (ambos extremos incluidos). */
	public boolean cubreFecha(LocalDate fecha) {
		return estado == EstadoMensualidad.ACTIVA
				&& !fecha.isBefore(fechaInicio)
				&& !fecha.isAfter(fechaFin);
	}

	public boolean cubreVehiculo(Vehiculo vehiculo) {
		return vehiculos.contains(vehiculo);
	}

	public void cancelar() {
		estado = EstadoMensualidad.CANCELADA;
	}

	public void marcarVencida() {
		estado = EstadoMensualidad.VENCIDA;
	}

	public Integer getIdMensualidad() { return idMensualidad; }
	public Cliente getCliente() { return cliente; }
	public LocalDate getFechaInicio() { return fechaInicio; }
	public LocalDate getFechaFin() { return fechaFin; }
	public BigDecimal getValorBase() { return valorBase; }
	public BigDecimal getDescuentoPct() { return descuentoPct; }
	public BigDecimal getValorTotal() { return valorTotal; }
	public EstadoMensualidad getEstado() { return estado; }
	public OffsetDateTime getCreadoEn() { return creadoEn; }
	public Set<Vehiculo> getVehiculos() { return Set.copyOf(vehiculos); }
}
