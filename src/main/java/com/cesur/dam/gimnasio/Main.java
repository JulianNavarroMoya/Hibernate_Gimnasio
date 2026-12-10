package com.cesur.dam.gimnasio;

import com.cesur.dam.gimnasio.service.HibernateService;

/**
 * Clase principal desde la que se prueban las historias H1 a H5.
 */
public class Main {

    public static void main(String[] args) {
        HibernateService servicio = new HibernateService();
        try {
            // Paso 1: comprobar que Hibernate conecta con la base de datos
            System.out.println("Conexión con Hibernate iniciada correctamente.");
        } finally {
            servicio.cerrar();
        }
    }
}
