# 🅿️ SOPHY's Parqueadero

Sistema web para la gestión de un parqueadero de **106 puestos** (84 cubiertos y 22 descubiertos): entradas y salidas, cobro por minuto, mensualidades, tarjetas de proximidad para clientes frecuentes, pagos y reportes.

![Java 25](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot 4](https://img.shields.io/badge/Spring_Boot-4.2-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL 18](https://img.shields.io/badge/PostgreSQL-18-336791?logo=postgresql&logoColor=white)
![CI](https://github.com/Jmateus04/sophys-parqueadero/actions/workflows/ci.yml/badge.svg)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=Jmateus04_sophys-parqueadero&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=Jmateus04_sophys-parqueadero)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=Jmateus04_sophys-parqueadero&metric=coverage)](https://sonarcloud.io/summary/new_code?id=Jmateus04_sophys-parqueadero)

> Proyecto de **Programación 2** (Universidad El Bosque, 2023) · versión 2026, con Git, pruebas automatizadas y documentación desde el primer commit.

## Estado

🚧 **En construcción.** Avance por etapas:

- [x] Esqueleto Spring Boot con PostgreSQL en Docker
- [x] Modelo de datos con Flyway ([documentación](docs/modelo-de-datos.md))
- [x] Entidades JPA, repositorios, pruebas e integración continua
- [ ] Seguridad: inicio de sesión, contraseña fuerte y bloqueo al tercer intento
- [ ] Entradas, salidas y cobro por minuto
- [ ] Pagos y mensualidades con sus descuentos
- [ ] Frontend en Angular
- [ ] Reportes en Excel, alertas por correo y trazabilidad

## Reglas del negocio

| Regla | Dónde se cumple |
|---|---|
| Cobro por minuto; la fracción de minuto se cobra completa | `Estadia.cerrar` |
| Se cobra con la tarifa vigente al momento de la entrada | `Estadia` guarda su tarifa |
| Las tarifas nunca se editan: se reemplazan y queda el historial | `Tarifa.cerrar` e índice `uq_tarifa_vigente` |
| Un vehículo no entra dos veces, un puesto no tiene dos vehículos | Índices únicos parciales en `estadia` |
| Bloqueo al tercer intento fallido, excepto el administrador | `Usuario.registrarIntentoFallido` y CHECK en la base |
| Mensualidad: 5 % con tarjeta (no Diners); en efectivo 15 %, 10 % o 5 % según vehículos | Tabla `parametro` |
| Reposición de tarjeta de proximidad: $20.000 | Tabla `parametro` |

## Cómo correrlo

Requisitos: **Java 25** y **Docker Desktop**.

```bash
git clone https://github.com/Jmateus04/sophys-parqueadero.git
cd sophys-parqueadero
docker compose up -d     # PostgreSQL en el puerto 5434
./mvnw spring-boot:run   # Flyway crea las tablas al arrancar
```

## Pruebas

```bash
./mvnw verify
```

Corre las pruebas unitarias de las reglas de negocio y las de integración contra PostgreSQL (necesitan `docker compose up -d`). JaCoCo deja el reporte de cobertura en `target/site/jacoco/index.html`.

En cada pull request, GitHub Actions compila, corre las pruebas y envía el análisis a [SonarQube Cloud](https://sonarcloud.io/summary/new_code?id=Jmateus04_sophys-parqueadero), que revisa errores, vulnerabilidades, duplicación y cobertura.

## Stack

Java 25 · Spring Boot 4.2 (Web MVC, Data JPA, Validation) · PostgreSQL 18 · Flyway · JUnit 5 · JaCoCo · Docker Compose · GitHub Actions · SonarQube Cloud
