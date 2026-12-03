# Modelo de datos

El esquema lo crea y lo versiona **Flyway** desde [`src/main/resources/db/migration`](../src/main/resources/db/migration). Hibernate solo valida que las entidades coincidan (`ddl-auto=validate`); nunca crea ni modifica tablas.

| Migración | Qué hace |
|---|---|
| `V1__esquema_inicial.sql` | 12 tablas con sus restricciones |
| `V2__datos_iniciales.sql` | 106 puestos, parámetros de descuento y la tarifa inicial |

## Diagrama

```mermaid
erDiagram
    USUARIO ||--o{ TARIFA : "crea"
    USUARIO ||--o{ PARAMETRO : "actualiza"
    USUARIO ||--o{ AUDITORIA : "genera"
    CLIENTE ||--o{ VEHICULO : "tiene"
    CLIENTE ||--o{ MENSUALIDAD : "contrata"
    CLIENTE ||--o{ TARJETA_PROXIMIDAD : "recibe"
    MENSUALIDAD ||--|{ MENSUALIDAD_VEHICULO : "cubre"
    VEHICULO ||--o{ MENSUALIDAD_VEHICULO : "incluido en"
    VEHICULO ||--o{ ESTADIA : "entra"
    PUESTO ||--o{ ESTADIA : "ocupado en"
    TARIFA ||--o{ ESTADIA : "se aplica a"
    MENSUALIDAD |o--o{ ESTADIA : "exime de pago"
    ESTADIA |o--o{ PAGO : "se cobra en"
    MENSUALIDAD |o--o{ PAGO : "se cobra en"
    TARJETA_PROXIMIDAD |o--o{ PAGO : "reposición"
    TARJETA_PROXIMIDAD |o--o| TARJETA_PROXIMIDAD : "reemplaza a"

    PUESTO {
        int id_puesto PK
        varchar codigo UK "C-01 ... D-22"
        varchar tipo "CUBIERTO | DESCUBIERTO"
        varchar estado "LIBRE | OCUPADO | FUERA_DE_SERVICIO"
    }
    VEHICULO {
        int id_vehiculo PK
        varchar placa UK "ABC123 o ABC12D"
        int id_cliente FK "nulo si es visitante"
    }
    TARIFA {
        int id_tarifa PK
        numeric valor_minuto
        timestamptz vigente_desde
        timestamptz vigente_hasta "nulo = vigente"
    }
    ESTADIA {
        int id_estadia PK
        int id_vehiculo FK
        int id_puesto FK
        int id_tarifa FK
        timestamptz entrada
        timestamptz salida
        int minutos
        numeric valor
    }
    PAGO {
        int id_pago PK
        varchar concepto "ESTADIA | MENSUALIDAD | REPOSICION_TARJETA"
        varchar medio "EFECTIVO | TARJETA_CREDITO | NEQUI | DAVIPLATA | DALE"
        varchar franquicia "solo tarjeta de crédito"
        numeric valor_base
        numeric descuento
        numeric valor_total
    }
    MENSUALIDAD {
        int id_mensualidad PK
        int id_cliente FK
        date fecha_inicio
        date fecha_fin
        numeric descuento_pct
        numeric valor_total
    }
```

## Reglas que impone la base de datos

Estas reglas se cumplen aunque alguien escriba directamente en la base, sin pasar por la aplicación:

| Regla | Cómo |
|---|---|
| Un vehículo no puede estar adentro dos veces | Índice único parcial `uq_estadia_vehiculo_abierta` sobre estadías sin salida |
| Un puesto no puede tener dos vehículos | Índice único parcial `uq_estadia_puesto_abierta` |
| Solo hay una tarifa vigente | Índice único parcial `uq_tarifa_vigente` |
| Las tarifas no se editan, se reemplazan | Cada cambio cierra la vigente (`vigente_hasta`) y crea otra: queda el historial |
| Una estadía cerrada siempre tiene minutos y valor | `ck_estadia_cierre` |
| Un pago siempre cuadra | `ck_pago_valores`: `valor_total = valor_base - descuento` |
| La franquicia solo existe con tarjeta de crédito | `ck_pago_franquicia` |
| Cada pago apunta a lo que cobra | `ck_pago_referencia_concepto` |
| La cuenta del administrador nunca se bloquea | `ck_usuario_admin_no_bloqueado` |
| Placas con formato colombiano | `ck_vehiculo_placa`: `ABC123` (carro) o `ABC12D` (moto) |
| Un cliente tiene máximo una tarjeta activa | Índice único parcial `uq_tarjeta_activa_cliente` |

## Decisiones

- **La estadía guarda la tarifa con la que entró.** Si el administrador cambia la tarifa mientras hay carros adentro, a ellos se les cobra la de su entrada.
- **Los descuentos son parámetros, no constantes en el código.** El administrador los puede cambiar, y el cambio genera una alerta por correo, como pide el enunciado.
- **Valores de dinero en `NUMERIC`**, que en Java se mapea a `BigDecimal`. Con `double`, 0.1 + 0.2 no da 0.3.
- **Fechas en `TIMESTAMPTZ`**, que en Java se mapea a `OffsetDateTime`, para no perder la zona horaria.
