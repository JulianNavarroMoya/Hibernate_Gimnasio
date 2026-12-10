# Hibernate Gimnasio

Práctica de Hibernate para la gestión de socios y pagos de un gimnasio.

## Tecnologías

- Java 27
- Maven
- Hibernate ORM 7.4.13.Final
- Lombok 1.18.48
- MySQL Connector/J 26.10.0
- MySQL local (puerto 3309), base de datos `ad`

## Base de datos

La aplicación usa la base de datos `ad` del MySQL local en el puerto 3309.
Las tablas necesarias son las del esquema del enunciado:

```sql
CREATE DATABASE IF NOT EXISTS ad;
USE ad;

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
El usuario y la contraseña **no** están en el fichero: se leen de las variables de entorno `DB_USER` y `DB_PASSWORD`.

En IntelliJ IDEA:

1. Abre `Run → Edit Configurations…` y selecciona `Main`.
2. En `Environment variables`, añade:
   - `DB_USER` = tu usuario de MySQL (por ejemplo `user`)
   - `DB_PASSWORD` = tu contraseña de MySQL

También puedes definirlas en la terminal antes de ejecutar:

```powershell
$env:DB_USER = "user"
$env:DB_PASSWORD = "tu_contraseña"
mvn compile
```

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

`Main` solo arranca `HibernateService` y llama a `ejecutar()`, que prueba las historias H1 a H5 en orden y muestra el resultado por consola.
