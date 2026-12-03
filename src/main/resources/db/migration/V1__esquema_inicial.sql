-- =====================================================================
-- SOPHY's Parqueadero · V1: esquema inicial
--
-- Las reglas que no se pueden romper viven en la base, no solo en Java:
-- un vehiculo no puede estar dos veces adentro, un puesto no puede tener
-- dos vehiculos, una tarifa no se edita (se reemplaza) y un pago siempre
-- cuadra. Asi se cumplen aunque alguien escriba en la base por otro lado.
--
-- Este archivo es inmutable una vez aplicado: los cambios van en V2, V3...
-- =====================================================================

-- ---------------------------------------------------------------------
-- Usuarios del sistema
-- ---------------------------------------------------------------------
CREATE TABLE usuario (
    id_usuario         SERIAL        PRIMARY KEY,
    username           VARCHAR(40)   NOT NULL UNIQUE,
    nombre             VARCHAR(100)  NOT NULL,
    correo             VARCHAR(120)  NOT NULL UNIQUE,
    password_hash      VARCHAR(100)  NOT NULL,
    rol                VARCHAR(15)   NOT NULL,
    intentos_fallidos  SMALLINT      NOT NULL DEFAULT 0,
    bloqueado          BOOLEAN       NOT NULL DEFAULT false,
    activo             BOOLEAN       NOT NULL DEFAULT true,
    ultimo_acceso      TIMESTAMPTZ,
    creado_en          TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ck_usuario_rol       CHECK (rol IN ('ADMIN', 'OPERADOR')),
    CONSTRAINT ck_usuario_intentos  CHECK (intentos_fallidos BETWEEN 0 AND 3),
    -- Enunciado: la cuenta se bloquea al tercer intento fallido, excepto la del administrador
    CONSTRAINT ck_usuario_admin_no_bloqueado CHECK (rol <> 'ADMIN' OR NOT bloqueado)
);

-- ---------------------------------------------------------------------
-- Parametros del negocio (descuentos, costos). Su cambio genera alerta por correo.
-- ---------------------------------------------------------------------
CREATE TABLE parametro (
    clave            VARCHAR(50)    PRIMARY KEY,
    valor            NUMERIC(12,2)  NOT NULL,
    descripcion      VARCHAR(200)   NOT NULL,
    actualizado_en   TIMESTAMPTZ    NOT NULL DEFAULT now(),
    id_usuario       INTEGER        REFERENCES usuario (id_usuario),
    CONSTRAINT ck_parametro_valor CHECK (valor >= 0)
);

-- ---------------------------------------------------------------------
-- Puestos: 84 cubiertos y 22 descubiertos (se cargan en V2)
-- ---------------------------------------------------------------------
CREATE TABLE puesto (
    id_puesto  SERIAL       PRIMARY KEY,
    codigo     VARCHAR(10)  NOT NULL UNIQUE,
    tipo       VARCHAR(12)  NOT NULL,
    estado     VARCHAR(20)  NOT NULL DEFAULT 'LIBRE',
    CONSTRAINT ck_puesto_tipo   CHECK (tipo IN ('CUBIERTO', 'DESCUBIERTO')),
    CONSTRAINT ck_puesto_estado CHECK (estado IN ('LIBRE', 'OCUPADO', 'FUERA_DE_SERVICIO'))
);

-- ---------------------------------------------------------------------
-- Clientes y vehiculos
-- ---------------------------------------------------------------------
CREATE TABLE cliente (
    id_cliente      SERIAL        PRIMARY KEY,
    tipo_documento  VARCHAR(3)    NOT NULL,
    documento       VARCHAR(20)   NOT NULL,
    nombres         VARCHAR(80)   NOT NULL,
    apellidos       VARCHAR(80)   NOT NULL,
    correo          VARCHAR(120),
    telefono        VARCHAR(20),
    creado_en       TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ck_cliente_tipo_documento CHECK (tipo_documento IN ('CC', 'CE', 'NIT', 'PAS')),
    CONSTRAINT uq_cliente_documento UNIQUE (tipo_documento, documento)
);

CREATE TABLE vehiculo (
    id_vehiculo  SERIAL       PRIMARY KEY,
    placa        VARCHAR(7)   NOT NULL UNIQUE,
    -- Visitante ocasional: sin cliente. Cliente frecuente o mensual: con cliente.
    id_cliente   INTEGER      REFERENCES cliente (id_cliente),
    creado_en    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    -- Placas colombianas: ABC123 (carro) o ABC12D (moto), siempre en mayusculas
    CONSTRAINT ck_vehiculo_placa CHECK (placa ~ '^[A-Z]{3}[0-9]{2}[0-9A-Z]$')
);
CREATE INDEX ix_vehiculo_cliente ON vehiculo (id_cliente);

-- ---------------------------------------------------------------------
-- Tarifas por minuto. Nunca se editan: cada cambio cierra la vigente y crea
-- una nueva, asi queda el historial que pide el enunciado.
-- ---------------------------------------------------------------------
CREATE TABLE tarifa (
    id_tarifa      SERIAL         PRIMARY KEY,
    valor_minuto   NUMERIC(10,2)  NOT NULL,
    vigente_desde  TIMESTAMPTZ    NOT NULL DEFAULT now(),
    vigente_hasta  TIMESTAMPTZ,
    id_usuario     INTEGER        REFERENCES usuario (id_usuario),
    CONSTRAINT ck_tarifa_valor  CHECK (valor_minuto > 0),
    CONSTRAINT ck_tarifa_fechas CHECK (vigente_hasta IS NULL OR vigente_hasta > vigente_desde)
);
-- Solo puede haber una tarifa vigente (sin fecha de cierre)
CREATE UNIQUE INDEX uq_tarifa_vigente ON tarifa ((true)) WHERE vigente_hasta IS NULL;

-- ---------------------------------------------------------------------
-- Mensualidades
-- ---------------------------------------------------------------------
CREATE TABLE mensualidad (
    id_mensualidad  SERIAL         PRIMARY KEY,
    id_cliente      INTEGER        NOT NULL REFERENCES cliente (id_cliente),
    fecha_inicio    DATE           NOT NULL,
    fecha_fin       DATE           NOT NULL,
    valor_base      NUMERIC(12,2)  NOT NULL,
    descuento_pct   NUMERIC(5,2)   NOT NULL DEFAULT 0,
    valor_total     NUMERIC(12,2)  NOT NULL,
    estado          VARCHAR(12)    NOT NULL DEFAULT 'ACTIVA',
    creado_en       TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT ck_mensualidad_fechas    CHECK (fecha_fin > fecha_inicio),
    CONSTRAINT ck_mensualidad_valores   CHECK (valor_base > 0 AND valor_total >= 0),
    CONSTRAINT ck_mensualidad_descuento CHECK (descuento_pct BETWEEN 0 AND 100),
    CONSTRAINT ck_mensualidad_estado    CHECK (estado IN ('ACTIVA', 'VENCIDA', 'CANCELADA'))
);
CREATE INDEX ix_mensualidad_cliente ON mensualidad (id_cliente);

-- Vehiculos cubiertos por cada mensualidad (el descuento depende de cuantos son)
CREATE TABLE mensualidad_vehiculo (
    id_mensualidad  INTEGER  NOT NULL REFERENCES mensualidad (id_mensualidad),
    id_vehiculo     INTEGER  NOT NULL REFERENCES vehiculo (id_vehiculo),
    PRIMARY KEY (id_mensualidad, id_vehiculo)
);

-- ---------------------------------------------------------------------
-- Tarjetas de proximidad para clientes frecuentes
-- ---------------------------------------------------------------------
CREATE TABLE tarjeta_proximidad (
    id_tarjeta   SERIAL       PRIMARY KEY,
    serial       VARCHAR(20)  NOT NULL UNIQUE,
    id_cliente   INTEGER      NOT NULL REFERENCES cliente (id_cliente),
    estado       VARCHAR(10)  NOT NULL DEFAULT 'ACTIVA',
    emitida_en   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    -- Si es reposicion de una tarjeta perdida, apunta a la anterior
    reemplaza_a  INTEGER      REFERENCES tarjeta_proximidad (id_tarjeta),
    CONSTRAINT ck_tarjeta_estado CHECK (estado IN ('ACTIVA', 'PERDIDA', 'INACTIVA'))
);
-- Un cliente tiene como maximo una tarjeta activa
CREATE UNIQUE INDEX uq_tarjeta_activa_cliente ON tarjeta_proximidad (id_cliente) WHERE estado = 'ACTIVA';

-- ---------------------------------------------------------------------
-- Estadias: cada entrada y salida de un vehiculo
-- ---------------------------------------------------------------------
CREATE TABLE estadia (
    id_estadia          SERIAL         PRIMARY KEY,
    id_vehiculo         INTEGER        NOT NULL REFERENCES vehiculo (id_vehiculo),
    id_puesto           INTEGER        NOT NULL REFERENCES puesto (id_puesto),
    -- Tarifa vigente al momento de la entrada: un cambio de tarifa no altera estadias abiertas
    id_tarifa           INTEGER        NOT NULL REFERENCES tarifa (id_tarifa),
    -- Si el vehiculo tiene mensualidad activa, la estadia no se cobra
    id_mensualidad      INTEGER        REFERENCES mensualidad (id_mensualidad),
    entrada             TIMESTAMPTZ    NOT NULL DEFAULT now(),
    salida              TIMESTAMPTZ,
    minutos             INTEGER,
    valor               NUMERIC(12,2),
    id_usuario_entrada  INTEGER        REFERENCES usuario (id_usuario),
    id_usuario_salida   INTEGER        REFERENCES usuario (id_usuario),
    CONSTRAINT ck_estadia_salida  CHECK (salida IS NULL OR salida >= entrada),
    -- Abierta: sin salida, minutos ni valor. Cerrada: con los tres.
    CONSTRAINT ck_estadia_cierre  CHECK ((salida IS NULL) = (minutos IS NULL) AND (salida IS NULL) = (valor IS NULL)),
    CONSTRAINT ck_estadia_valores CHECK (minutos IS NULL OR (minutos >= 0 AND valor >= 0))
);
-- Un vehiculo no puede estar adentro dos veces, ni un puesto tener dos vehiculos
CREATE UNIQUE INDEX uq_estadia_vehiculo_abierta ON estadia (id_vehiculo) WHERE salida IS NULL;
CREATE UNIQUE INDEX uq_estadia_puesto_abierta   ON estadia (id_puesto)   WHERE salida IS NULL;
CREATE INDEX ix_estadia_entrada ON estadia (entrada);

-- ---------------------------------------------------------------------
-- Pagos: estadias, mensualidades y reposicion de tarjetas
-- ---------------------------------------------------------------------
CREATE TABLE pago (
    id_pago         SERIAL         PRIMARY KEY,
    concepto        VARCHAR(20)    NOT NULL,
    id_estadia      INTEGER        REFERENCES estadia (id_estadia),
    id_mensualidad  INTEGER        REFERENCES mensualidad (id_mensualidad),
    id_tarjeta      INTEGER        REFERENCES tarjeta_proximidad (id_tarjeta),
    medio           VARCHAR(20)    NOT NULL,
    -- Solo para tarjeta de credito: la franquicia decide descuentos (Diners no tiene)
    franquicia      VARCHAR(15),
    valor_base      NUMERIC(12,2)  NOT NULL,
    descuento       NUMERIC(12,2)  NOT NULL DEFAULT 0,
    valor_total     NUMERIC(12,2)  NOT NULL,
    -- Numero de aprobacion del datafono o de la transferencia
    referencia      VARCHAR(60),
    fecha           TIMESTAMPTZ    NOT NULL DEFAULT now(),
    id_usuario      INTEGER        REFERENCES usuario (id_usuario),
    CONSTRAINT ck_pago_concepto CHECK (concepto IN ('ESTADIA', 'MENSUALIDAD', 'REPOSICION_TARJETA')),
    CONSTRAINT ck_pago_medio CHECK (medio IN ('EFECTIVO', 'TARJETA_CREDITO', 'NEQUI', 'DAVIPLATA', 'DALE')),
    CONSTRAINT ck_pago_franquicia CHECK (
        (medio = 'TARJETA_CREDITO' AND franquicia IN ('VISA', 'MASTERCARD', 'AMEX', 'DINERS'))
        OR (medio <> 'TARJETA_CREDITO' AND franquicia IS NULL)),
    -- El pago apunta exactamente a lo que cobra su concepto
    CONSTRAINT ck_pago_referencia_concepto CHECK (
        (concepto = 'ESTADIA'            AND id_estadia IS NOT NULL AND id_mensualidad IS NULL AND id_tarjeta IS NULL) OR
        (concepto = 'MENSUALIDAD'        AND id_estadia IS NULL AND id_mensualidad IS NOT NULL AND id_tarjeta IS NULL) OR
        (concepto = 'REPOSICION_TARJETA' AND id_estadia IS NULL AND id_mensualidad IS NULL AND id_tarjeta IS NOT NULL)),
    -- El pago siempre cuadra
    CONSTRAINT ck_pago_valores CHECK (valor_base >= 0 AND descuento >= 0 AND descuento <= valor_base
                                      AND valor_total = valor_base - descuento)
);
CREATE INDEX ix_pago_fecha ON pago (fecha);

-- ---------------------------------------------------------------------
-- Auditoria: trazabilidad de cada operacion
-- ---------------------------------------------------------------------
CREATE TABLE auditoria (
    id_auditoria  BIGSERIAL    PRIMARY KEY,
    fecha         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    id_usuario    INTEGER      REFERENCES usuario (id_usuario),
    accion        VARCHAR(40)  NOT NULL,
    entidad       VARCHAR(40)  NOT NULL,
    id_entidad    VARCHAR(40),
    detalle       JSONB
);
CREATE INDEX ix_auditoria_fecha ON auditoria (fecha);
