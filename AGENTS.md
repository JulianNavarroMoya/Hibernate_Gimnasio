# AGENT.md

Instrucciones para el agente que ayuda a resolver el ejercicio.

Este archivo está rellenado para la **Práctica de Hibernate: Gimnasio** (Acceso a Datos, 2.º DAM, CESUR). Las referencias entre paréntesis (T1, T1.5, T2, T3, T4) indican de qué tema de los apuntes viene cada elemento. Las referencias "(enunciado)" indican lo que pide la práctica y que no aparece en los apuntes.

Si el enunciado y estas instrucciones se contradicen, prevalece el enunciado.

---

## 1. Ejercicio

### Título
Práctica de Hibernate: Gimnasio

### Descripción
Un gimnasio quiere llevar el control de sus socios y de los pagos que hacen. Cada socio tiene un plan (mensual o anual) y un historial de pagos con su fecha, concepto e importe. En esta práctica solo trabajarás con Hibernate: la base de datos ya existe y las entidades y el servicio. Es una versión reducida del examen, con la misma estructura.

### Instrucciones generales
* Crea un proyecto Maven desde cero con un servicio `HibernateService` y una clase `Main` que lo pruebe.
* El diseño es libre: decides las entidades, los parámetros y la configuración, pero cada método debe llamarse como indica su historia.
* La base de datos MySQL local `gimnasio` está **vacía** al empezar. Ejecuta el esquema del Anexo A antes de comenzar. Los datos de prueba los creas tú desde el `Main`.
* Trabaja con commits atómicos: al menos uno por historia, con el formato `H2 buscarFichaCompleta`.

### Historias de usuario
* **H1 guardarSocioConPagos.** Como recepcionista, quiero guardar un socio nuevo junto con sus pagos en una sola operación.
* **H2 buscarFichaCompleta.** Como recepcionista, quiero ver la ficha completa de un socio con todos sus pagos.
* **H3 moverPago.** Como recepcionista, quiero corregir un pago que se registró en el socio equivocado, pasándolo a otro socio. Se indica el id del pago y el id del socio de destino. El pago debe dejar de pertenecer al socio original y pasar al de destino, conservando su fecha, concepto e importe. Si el pago o el socio de destino no existen, no debe cambiar nada.
* **H4 pagosAltos.** Como gerente, quiero listar los pagos cuyo importe supere un importe dado, para revisar los más altos. El importe mínimo se pasa como parámetro. De cada pago se muestra su fecha, concepto e importe y el nombre del socio, ordenados de mayor a menor importe.
* **H5 eliminarPago.** Como recepcionista, quiero eliminar un pago de un socio para que desaparezca también de la base de datos.

### Ejercicio a realizar
Implementa un proyecto Maven que resuelva las historias H1 a H5. Debe cumplir:
* Un servicio `HibernateService` que gestiona su propia conexión mediante `hibernate.cfg.xml`.
* Clase principal `Main`, desde la que se prueba cada historia en orden, partiendo de la base de datos vacía.

### Relación
La relación entre `Socio` y `Pago` debe mapearse en Hibernate como **bidireccional (1 a N)**.

### Anexo A. Estructura de la base de datos (MySQL)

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

---

## 2. Tecnologías

* Java JDK: 27 (OpenJDK)
* Maven: 3.9.16 (el incluido en IntelliJ IDEA)
* Hibernate ORM (`hibernate-core`): 7.4.13.Final (enunciado)
* Driver MySQL (MySQL Connector/J): 26.10.0
* Lombok: 1.18.48
* Base de datos: MySQL local (MySQL 8), base de datos `gimnasio`
* IDE: IntelliJ IDEA

Maven aparece en los apuntes (T2, apartado 1). Hibernate **no aparece en los apuntes**: lo pide el enunciado de esta práctica.

---

## 3. Reglas para el agente

1. Lee el enunciado completo (sección 1) antes de escribir nada.
2. Antes de añadir, quitar o modificar cualquier método, pregunta primero y espera confirmación. Los nombres de los métodos de las historias (`guardarSocioConPagos`, `buscarFichaCompleta`, `moverPago`, `pagosAltos`, `eliminarPago`) son fijos. Sus parámetros y tipos de retorno son libres.
3. Usa un código sencillo, pensado para alumnos. No optimices ni añadas complejidad que no pida el enunciado.
4. Usa lo que aparece en los apuntes (sección 4) y lo que pide el enunciado (Hibernate, sección 4.9). Si necesitas algo que no está en ninguno, pregunta antes.
5. Explica el código en comentarios breves en español, sin escribir ensayos.
6. No añadas funcionalidades extra (menús, logs de adorno, validaciones, hilos, interfaz gráfica) salvo que se pidan.
7. Antes de dar el código por bueno, comprueba que cada historia se comporta como indica su texto, probándola desde `Main` sobre la base de datos vacía y en orden H1 a H5.
8. No escribas la contraseña real de MySQL en ningún fichero que vaya al repositorio (sección 9.2).

---

## 4. Permitido según los apuntes

### 4.1 Java básico (T2, T3)
* Clases, constructores, atributos `private` y métodos `public`; modificadores de acceso (T2, T3)
* Herencia, interfaces, clases abstractas (T2, apartado 2.1)
* `String`: `equals()`, `toUpperCase()`, `length()` (T2, T3)
* `while`, `for`, `for-each`, `if`, `break` (T2, T3)
* `try` / `catch` / `finally` y `try-with-resources` (T2, T3)
* `System.out.println` y `System.err.println` (T3)
* `final` para constantes (T2, T3)

### 4.2 Maven y arquitectura de paquetes (T2)
* `pom.xml` con `groupId`, `artifactId`, `version`, `packaging`, `properties`, `dependencies` (con `scope`), `plugins` y `repositories`
* Comandos `mvn clean`, `mvn compile`, `mvn test`, `mvn package`, `mvn install`
* Estructura estándar: `src/main/java`, `src/main/resources`, `src/test/java` y `target/`
* Paquetes por capas: `model`, `dao`, `service`, `util`, `exception`

### 4.3 Java moderno y calidad (T2)
* Lambdas, referencias a métodos y API de streams (`stream()`, `filter()`, `map()`, `sorted()`, `collect()`) (T2, apartado 2.3)
* Records para datos inmutables (T2, apartado 2.2)
* Excepciones personalizadas, checked y unchecked (T2, apartado 3.1)
* Logging con un logger en lugar de `System.out` (T2, T3)
* Lombok (`@Getter`, `@Setter`, `@ToString`, `@Data`, `@Builder`, constructores) (T2, apartado 3.2)
* Javadoc con `@param`, `@return` y `@throws` (T2, apartado 3.3)

### 4.4 Colecciones (T2, apartado 4)
* `ArrayList`, `HashMap`, `HashSet`, `Iterator`. Para la relación `Socio`–`Pago`, una lista (`List<Pago>`) es la opción natural.

### 4.5 Principios de diseño (T1)
* Separación de responsabilidades (SoC), bajo acoplamiento y alta cohesión, SOLID
* Arquitectura por capas (entidades, acceso a datos, servicio). Patrón DAO (T4, apartado 9)

### 4.6 Git y control de versiones (T1.5)
* `init`, `config`, `status`, `add`, `commit`, `branch`, `merge`, `push`, `revert`, `.gitignore` y `README.md` (T1.5)
* Commits pequeños, atómicos y con mensaje claro (T1.5)

### 4.7 JDBC y bases de datos (T4, solo como referencia)
* Ideas del tema de bases de datos que se aplican igual con Hibernate: transacciones con `commit()` y `rollback()`, validar antes de guardar, no propagar excepciones técnicas fuera de la capa de acceso a datos, y usar MySQL en servidor (T4, apartados 6 y 11)
* **No usar JDBC directo** en esta práctica: el acceso a datos es con Hibernate (enunciado).

### 4.8 Persistencia en ficheros (T3)
* No aplica a esta práctica. No uses ficheros para guardar socios ni pagos: la persistencia es la base de datos.

### 4.9 Hibernate (enunciado, no aparece en los apuntes)

Lo que pide la práctica. Usa solo lo necesario para resolver las historias.

* Configuración: `hibernate.cfg.xml` en `src/main/resources` con la URL, el usuario, la contraseña, el dialecto de MySQL y el driver (enunciado)
* Construcción de la sesión: `Configuration`, `SessionFactory`, `Session` (enunciado)
* Transacciones: `session.beginTransaction()`, `commit()`, `rollback()` (enunciado)
* Operaciones básicas: `persist()` o `save()`, `get()` o `find()`, `remove()` o `delete()`, y `merge()` si hace falta (enunciado)
* Consultas HQL con `createQuery()` y parámetros con nombre (`:importe`) para H4 (enunciado)
* Mapeo con anotaciones JPA: `@Entity`, `@Table`, `@Id`, `@GeneratedValue(strategy = IDENTITY)`, `@Column`, `@OneToMany(mappedBy = ...)`, `@ManyToOne`, `@JoinColumn(name = "socio_id")` (enunciado)
* Relación bidireccional 1 a N: `Socio` tiene `List<Pago>` y `Pago` tiene `Socio` (enunciado)
* Cerrar la sesión y la `SessionFactory` al terminar (enunciado)

---

## 5. Prohibido según los apuntes

### 5.1 No aparece en el temario (no usar)
Estos elementos no aparecen en ninguno de los temas de los apuntes. No los uses sin preguntar antes.

**Red y concurrencia**
* Sockets, UDP, Java NIO avanzado, hilos (`Thread`, `Runnable`, `ExecutorService`)

**Otros**
* Interfaces gráficas (JavaFX)
* Frameworks distintos de Hibernate, como Spring o Spring Boot. Los apuntes solo los mencionan de pasada.
* Integración de IA en el código Java (por ejemplo, Ollama)

**Excepción:** Hibernate, que aparece en el enunciado de esta práctica (sección 4.9), no está prohibido.

### 5.2 Está en el temario, pero no usar salvo que el enunciado lo pida
Estos elementos sí aparecen en los apuntes, pero no son necesarios en esta práctica. No añadas complejidad que no se pida.

* `Scanner`, `BufferedReader` y cualquier lectura de teclado o de fichero: la práctica no lee datos del usuario
* Serialización con `ObjectOutputStream` / `ObjectInputStream`
* Jackson, OpenCSV, XML y JAXB
* Logging con SLF4J, Logback o Log4j2 (permitido, pero no obligatorio)
* JDBC directo (`Connection`, `PreparedStatement`, `ResultSet`) y DAO con JDBC: el acceso es con Hibernate
* `switch` con expresiones (`->`) y `var`

Si crees que hace falta algo de la sección 5, pregunta antes de usarlo.

---

## 6. Estructura de archivos

```
gimnasio/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── [RELLENAR: paquete, por ejemplo com.cesur.dam.gimnasio]/
        │       ├── HibernateService.java
        │       ├── Main.java
        │       └── [entidades: nombres libres, recomendado Socio.java y Pago.java]
        └── resources/
            └── hibernate.cfg.xml
```

El enunciado no fija el nombre de las entidades: son libres.

---

## 7. Esqueleto proporcionado

No hay esqueleto: el diseño es libre. Lo único fijo es:

* La clase `HibernateService`, que gestiona su propia conexión mediante `hibernate.cfg.xml`.
* La clase `Main`, que prueba H1 a H5 en orden desde la base de datos vacía.
* Los nombres de los métodos de las historias: `guardarSocioConPagos`, `buscarFichaCompleta`, `moverPago`, `pagosAltos`, `eliminarPago`.

---

## 8. Criterios de entrega

* [ ] El proyecto Maven compila sin errores.
* [ ] `HibernateService` gestiona su propia conexión con `hibernate.cfg.xml`.
* [ ] La base de datos `gimnasio` se crea con el esquema del Anexo A.
* [ ] `Main` prueba H1 a H5 en orden, partiendo de la base de datos vacía.
* [ ] H1 `guardarSocioConPagos`: guarda el socio y sus pagos en una sola operación.
* [ ] H2 `buscarFichaCompleta`: devuelve el socio con todos sus pagos.
* [ ] H3 `moverPago`: el pago pasa al socio de destino conservando fecha, concepto e importe. Si el pago o el socio de destino no existen, no cambia nada.
* [ ] H4 `pagosAltos`: recibe el importe mínimo como parámetro y muestra fecha, concepto, importe y nombre del socio, ordenados de mayor a menor importe.
* [ ] H5 `eliminarPago`: el pago desaparece del socio y de la base de datos.
* [ ] La relación `Socio`–`Pago` es bidireccional 1 a N.
* [ ] Hay al menos un commit por historia, con el formato `H<n> <nombre de la historia>` (por ejemplo, `H2 buscarFichaCompleta`).
* [ ] El código es sencillo y tiene comentarios breves en español.
* [ ] Se respetan las buenas prácticas de la sección 9.

---

## 9. Buenas prácticas (según los apuntes y el enunciado)

### 9.1 Hacer

**Control de versiones (T1.5, enunciado)**
* Hacer commits atómicos: al menos uno por historia, con el formato `H<n> <nombre>`.
* Mantener un `.gitignore` para `target/`, `.idea/` y cualquier fichero con credenciales (T1.5, T3)
* Incluir un `README.md` con la descripción del proyecto y cómo ejecutarlo (T1.5)

**Java y calidad (T2)**
* Organizar el proyecto con Maven y una estructura de paquetes coherente (T2)
* Usar excepciones específicas y tratar cada error según su tipo (T2)
* Documentar las clases públicas con Javadoc (T2)
* Usar records para datos inmutables, si encajan (T2)

**Hibernate y base de datos (enunciado; principios de T4)**
* Cerrar siempre la sesión y la transacción, con `commit()` o `rollback()` en caso de error (T4, apartado 11)
* Agrupar en una transacción las operaciones que deben completarse todas o ninguna, como guardar un socio con sus pagos o mover un pago (T4, apartado 11)
* Validar los datos antes de guardarlos: nombre y plan obligatorios, importe obligatorio (T4, apartado 11)
* Comprobar que el pago y el socio de destino existen antes de mover un pago (enunciado H3)
* Guardar las credenciales fuera del código fuente y del repositorio (T4, apartado 10)

**Inteligencia artificial (T1.5)**
* Revisar siempre el código generado por la IA antes de usarlo.
* Pedir tests para el código generado si se usan.

### 9.2 No hacer

**Control de versiones (T1.5, T3)**
* No subir a Git contraseñas, datos personales ni ficheros generados (`target/`, `.idea/`).
* No subir la contraseña real de MySQL en `hibernate.cfg.xml`. Usa un valor de ejemplo en el repositorio, o una variable de entorno (T4, apartado 10).
* No usar `git reset --hard` para deshacer cambios ya publicados. Usa `git revert` (T1.5).

**Java y calidad (T2, T3)**
* No capturar `Exception` genérica cuando se puede capturar una excepción concreta (T2).
* No usar `e.printStackTrace()` en producción (T2, T3).
* No dejar un `catch` vacío (T2).

**Hibernate y base de datos (T4, enunciado)**
* No construir consultas concatenando cadenas: usa HQL con parámetros (T4, apartado 11).
* No dejar una sesión o una transacción abiertas sin cerrar (T4, apartado 11).
* No ejecutar un `DELETE` ni un `UPDATE` sin condición salvo que se pretenda afectar a todo (T4, apartado 11).
* No devolver `null` en listas: devuelve una lista vacía (T4).
* No llamar a `Optional.get()` sin comprobar antes que el valor existe (T4).
* No dejar que una excepción técnica de Hibernate salga de la capa de acceso a datos (T4, apartado 11).

---

Si en algún punto el enunciado contradice estas instrucciones, prevalece el enunciado. Pregunta antes de seguir.