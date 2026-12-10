package com.cesur.dam.gimnasio.service;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Servicio de acceso a datos con Hibernate.
 * Abre la conexión con la base de datos a partir de hibernate.cfg.xml.
 */
public class HibernateService {

    private final SessionFactory sessionFactory;

    public HibernateService() {
        // Lee hibernate.cfg.xml y construye la fábrica de sesiones
        sessionFactory = new Configuration().configure().buildSessionFactory();
    }

    /**
     * Cierra la conexión con la base de datos.
     */
    public void cerrar() {
        sessionFactory.close();
    }
}
