-- =====================================================================
-- SOPHY's Parqueadero · V2: datos iniciales que el sistema necesita para operar
-- =====================================================================

-- 84 puestos cubiertos (C-01 a C-84) y 22 descubiertos (D-01 a D-22)
INSERT INTO puesto (codigo, tipo)
SELECT 'C-' || lpad(n::text, 2, '0'), 'CUBIERTO' FROM generate_series(1, 84) n;

INSERT INTO puesto (codigo, tipo)
SELECT 'D-' || lpad(n::text, 2, '0'), 'DESCUBIERTO' FROM generate_series(1, 22) n;

-- Reglas de descuento y costos del enunciado. El administrador puede cambiarlas.
INSERT INTO parametro (clave, valor, descripcion) VALUES
    ('DESCUENTO_MENSUAL_TARJETA_PCT',         5,     'Descuento de la mensualidad pagada con tarjeta de credito (no aplica a Diners)'),
    ('DESCUENTO_MENSUAL_EFECTIVO_1_PCT',      15,    'Descuento de la mensualidad en efectivo con un vehiculo'),
    ('DESCUENTO_MENSUAL_EFECTIVO_2_PCT',      10,    'Descuento de la mensualidad en efectivo con dos vehiculos'),
    ('DESCUENTO_MENSUAL_EFECTIVO_3_MAS_PCT',  5,     'Descuento de la mensualidad en efectivo con tres o mas vehiculos'),
    ('VALOR_REPOSICION_TARJETA',              20000, 'Costo de reponer una tarjeta de proximidad perdida'),
    ('VALOR_MENSUALIDAD_BASE',                180000, 'Valor de la mensualidad por vehiculo antes de descuentos (valor de ejemplo)');

-- Tarifa inicial de ejemplo. Se reemplaza desde el sistema, sin editar esta fila.
INSERT INTO tarifa (valor_minuto) VALUES (130.00);
