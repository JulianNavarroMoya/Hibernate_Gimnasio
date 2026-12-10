package com.cesur.dam.gimnasio.service;

import com.cesur.dam.gimnasio.model.Pago;
import com.cesur.dam.gimnasio.model.Socio;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

/**
 * Servicio de acceso a datos con Hibernate.
 * Abre la conexión con la base de datos a partir de hibernate.cfg.xml.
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
     * Cierra la conexión con la base de datos.
     */
    public void cerrar() {
        sessionFactory.close();
    }
}
