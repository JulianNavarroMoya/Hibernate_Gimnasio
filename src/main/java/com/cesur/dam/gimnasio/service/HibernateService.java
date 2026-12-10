package com.cesur.dam.gimnasio.service;

import com.cesur.dam.gimnasio.model.Pago;
import com.cesur.dam.gimnasio.model.Socio;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.time.LocalDate;
import java.util.List;

/**
 * Servicio de acceso a datos con Hibernate.
 * Abre la conexión con la base de datos a partir de hibernate.cfg.xml
 * y contiene la ejecución de las historias H1 a H5.
 */
public class HibernateService {

    private final SessionFactory sessionFactory;

    public HibernateService() {
        // Lee hibernate.cfg.xml y construye la fábrica de sesiones
        Configuration configuration = new Configuration().configure();

        // Credenciales desde variables de entorno: no se guardan en el repositorio
        String usuario = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");
        if (usuario == null || usuario.isBlank() || password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Faltan las variables de entorno DB_USER y DB_PASSWORD");
        }
        configuration.setProperty("hibernate.connection.username", usuario);
        configuration.setProperty("hibernate.connection.password", password);

        sessionFactory = configuration.buildSessionFactory();
    }

    /**
     * Ejecuta las historias H1 a H5 en orden, partiendo de una base de datos vacía.
     */
    public void ejecutar() {
        // H1: guardar un socio nuevo con dos pagos en una sola operación
        Socio socio = new Socio("Ana Pérez", "mensual", "600111222");
        Pago pago1 = new Pago(LocalDate.of(2026, 1, 10), "Cuota enero", 35.00, socio);
        Pago pago2 = new Pago(LocalDate.of(2026, 2, 10), "Cuota febrero", 45.00, socio);
        socio.getPagos().add(pago1);
        socio.getPagos().add(pago2);

        guardarSocioConPagos(socio);

        System.out.println("H1: socio guardado con id " + socio.getId()
                + " y " + socio.getPagos().size() + " pagos.");
        for (Pago pago : socio.getPagos()) {
            System.out.println("   Pago id " + pago.getId() + ": " + pago.getConcepto()
                    + " (" + pago.getImporte() + " €)");
        }

        // H2: ficha completa del socio con todos sus pagos
        Socio ficha = buscarFichaCompleta(socio.getId());
        if (ficha == null) {
            System.out.println("H2: no existe el socio con id " + socio.getId());
        } else {
            System.out.println("H2: ficha de " + ficha.getNombre()
                    + " (plan " + ficha.getPlan() + ", teléfono " + ficha.getTelefono() + ")");
            for (Pago pago : ficha.getPagos()) {
                System.out.println("   " + pago.getFecha() + " - " + pago.getConcepto()
                        + " - " + pago.getImporte() + " €");
            }
        }

        // H3: crear otro socio y moverle un pago del primero
        Socio socioDestino = new Socio("Luis Gómez", "anual", "600333444");
        guardarSocioConPagos(socioDestino);

        Pago pagoMovido = socio.getPagos().get(0);
        boolean movido = moverPago(pagoMovido.getId(), socioDestino.getId());
        System.out.println("H3: pago " + pagoMovido.getId() + " movido a "
                + socioDestino.getNombre() + ": " + movido);
        System.out.println("   " + pagoMovido.getFecha() + " - " + pagoMovido.getConcepto()
                + " - " + pagoMovido.getImporte() + " €");

        // Si el pago o el socio de destino no existen, no cambia nada
        System.out.println("H3: mover un pago inexistente devuelve "
                + moverPago(999999, socioDestino.getId()));
        System.out.println("H3: mover a un socio inexistente devuelve "
                + moverPago(pagoMovido.getId(), 999999));

        // Comprobar el resultado consultando las dos fichas
        Socio fichaOrigen = buscarFichaCompleta(socio.getId());
        Socio fichaDestino = buscarFichaCompleta(socioDestino.getId());
        System.out.println("H3: " + fichaOrigen.getNombre() + " tiene ahora estos pagos: "
                + fichaOrigen.getPagos().size());
        System.out.println("H3: " + fichaDestino.getNombre() + " tiene ahora estos pagos: "
                + fichaDestino.getPagos().size());

        // H4: pagos que superan un importe mínimo, de mayor a menor
        double importeMinimo = 30.00;
        List<Pago> pagosAltos = pagosAltos(importeMinimo);
        System.out.println("H4: pagos con importe mayor que " + importeMinimo
                + " € (de mayor a menor):");
        if (pagosAltos.isEmpty()) {
            System.out.println("   No hay pagos por encima de ese importe.");
        }
        for (Pago pago : pagosAltos) {
            System.out.println("   " + pago.getFecha() + " - " + pago.getConcepto()
                    + " - " + pago.getImporte() + " € - " + pago.getSocio().getNombre());
        }

        // H5: eliminar un pago del socio (el que le queda a Ana)
        int idPagoEliminar = fichaOrigen.getPagos().get(0).getId();
        boolean eliminado = eliminarPago(idPagoEliminar);
        System.out.println("H5: pago " + idPagoEliminar + " eliminado: " + eliminado);

        // Comprobar en la base de datos que ya no queda ese pago
        Socio fichaSinPago = buscarFichaCompleta(socio.getId());
        System.out.println("H5: " + fichaSinPago.getNombre() + " tiene ahora estos pagos: "
                + fichaSinPago.getPagos().size());
        System.out.println("H5: eliminar un pago inexistente devuelve "
                + eliminarPago(999999));
    }

    /**
     * Guarda un socio nuevo junto con todos sus pagos en una sola transacción.
     *
     * @param socio socio con su lista de pagos ya rellena
     */
    public void guardarSocioConPagos(Socio socio) {
        // Validar los datos obligatorios antes de guardar
        if (socio == null) {
            throw new IllegalArgumentException("El socio no puede ser null");
        }
        if (socio.getNombre() == null || socio.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del socio es obligatorio");
        }
        if (socio.getPlan() == null || socio.getPlan().isBlank()) {
            throw new IllegalArgumentException("El plan del socio es obligatorio");
        }
        for (Pago pago : socio.getPagos()) {
            if (pago.getImporte() <= 0) {
                throw new IllegalArgumentException("El importe del pago debe ser mayor que cero");
            }
        }

        Session session = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            // cascade = ALL: al guardar el socio se guardan también sus pagos
            session.persist(socio);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null) {
                tx.rollback();
            }
            throw new IllegalStateException("No se pudo guardar el socio con sus pagos", e);
        } finally {
            session.close();
        }
    }

    /**
     * Devuelve la ficha completa de un socio con todos sus pagos.
     *
     * @param idSocio id del socio que se quiere consultar
     * @return el socio con sus pagos cargados, o null si no existe
     */
    public Socio buscarFichaCompleta(int idSocio) {
        Session session = sessionFactory.openSession();
        try {
            // join fetch: carga los pagos dentro de la sesión (si no, llegarían vacíos)
            String hql = "select distinct s from Socio s left join fetch s.pagos where s.id = :id";
            return session.createQuery(hql, Socio.class)
                    .setParameter("id", idSocio)
                    .uniqueResult();
        } catch (RuntimeException e) {
            throw new IllegalStateException("No se pudo buscar la ficha del socio", e);
        } finally {
            session.close();
        }
    }

    /**
     * Mueve un pago de un socio a otro conservando su fecha, concepto e importe.
     * Si el pago o el socio de destino no existen, no cambia nada.
     *
     * @param idPago         id del pago que se quiere mover
     * @param idSocioDestino id del socio que recibirá el pago
     * @return true si se movió, false si el pago o el socio no existen
     */
    public boolean moverPago(int idPago, int idSocioDestino) {
        Session session = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();

            Pago pago = session.get(Pago.class, idPago);
            Socio destino = session.get(Socio.class, idSocioDestino);

            // Si alguno no existe, no se cambia nada
            if (pago == null || destino == null) {
                tx.rollback();
                return false;
            }

            // Quitar el pago del socio original y añadirlo al destino
            Socio origen = pago.getSocio();
            origen.getPagos().remove(pago);
            pago.setSocio(destino);          // lado propietario de la relación
            destino.getPagos().add(pago);

            tx.commit();
            return true;
        } catch (RuntimeException e) {
            if (tx != null) {
                tx.rollback();
            }
            throw new IllegalStateException("No se pudo mover el pago", e);
        } finally {
            session.close();
        }
    }

    /**
     * Devuelve los pagos cuyo importe supera el mínimo indicado,
     * ordenados de mayor a menor importe.
     *
     * @param importeMinimo importe mínimo (el pago debe ser mayor que este valor)
     * @return lista de pagos ordenada de mayor a menor (nunca null)
     */
    public List<Pago> pagosAltos(double importeMinimo) {
        Session session = sessionFactory.openSession();
        try {
            // join fetch para poder mostrar el nombre del socio fuera de la sesión
            String hql = "select p from Pago p join fetch p.socio "
                    + "where p.importe > :importe order by p.importe desc";
            return session.createQuery(hql, Pago.class)
                    .setParameter("importe", importeMinimo)
                    .list();
        } catch (RuntimeException e) {
            throw new IllegalStateException("No se pudieron listar los pagos altos", e);
        } finally {
            session.close();
        }
    }

    /**
     * Elimina un pago de su socio y de la base de datos.
     *
     * @param idPago id del pago que se quiere eliminar
     * @return true si se eliminó, false si el pago no existe
     */
    public boolean eliminarPago(int idPago) {
        Session session = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();

            Pago pago = session.get(Pago.class, idPago);
            if (pago == null) {
                tx.rollback();
                return false;
            }

            // Quitarlo de la lista del socio y borrarlo de la base de datos
            pago.getSocio().getPagos().remove(pago);
            session.remove(pago);

            tx.commit();
            return true;
        } catch (RuntimeException e) {
            if (tx != null) {
                tx.rollback();
            }
            throw new IllegalStateException("No se pudo eliminar el pago", e);
        } finally {
            session.close();
        }
    }

    /**
     * Cierra la conexión con la base de datos.
     */
    public void cerrar() {
        sessionFactory.close();
    }
}
