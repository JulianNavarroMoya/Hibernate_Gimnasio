# Hibernate Gimnasio

Práctica de Hibernate para la gestión de socios y pagos de un gimnasio.

## Tecnologías

- Java 27
- Maven
- Hibernate ORM 7.4.13.Final
- Lombok 1.18.48
- MySQL Connector/J 26.10.0
- MySQL local, base de datos `gimnasio`

## Base de datos

Antes de ejecutar el programa hay que crear la base de datos con el esquema del enunciado:

```sql
CREATE DATABASE IF NOT EXISTS gimnasio;
USE gimnasio;

CREATE TABLE socio (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL,
  plan VARCHAR(20) NOT NULL,
  telefono VARCHAR(20)
);

CREATE TABLE pago (
  id INT AUTO_INCREMENT PRIMARY KEY,
  fecha DATE NOT NULL,
  concepto VARCHAR(100),
  importe DECIMAL(8,2) NOT NULL,
  socio_id INT NOT NULL,
  FOREIGN KEY (socio_id) REFERENCES socio(id)
);
```

## Configuración

La conexión se configura en `src/main/resources/hibernate.cfg.xml`.
El repositorio incluye credenciales de ejemplo (`root` / `CAMBIAR`).
Para ejecutar en local, cambia la contraseña en ese fichero, pero **no subas ese cambio al repositorio**.

## Ejecución

1. Vaciar las tablas para partir de una base de datos vacía:

```sql
DELETE FROM pago;
DELETE FROM socio;
```

2. Compilar:

```
mvn clean compile
```

3. Ejecutar la clase `com.cesur.dam.gimnasio.Main` desde IntelliJ IDEA.

`Main` prueba las historias H1 a H5 en orden y muestra el resultado por consola.
