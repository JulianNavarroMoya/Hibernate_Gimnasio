package com.cesur.dam.gimnasio;

import com.cesur.dam.gimnasio.service.HibernateService;

/**
 * Clase principal: solo arranca el servicio y ejecuta las historias H1 a H5.
 */
public class Main {

    public static void main(String[] args) {
        HibernateService servicio = null;
        try {
            servicio = new HibernateService();
            servicio.ejecutar();
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("Error: " + e.getMessage());
        } finally {
            if (servicio != null) {
                servicio.cerrar();
            }
        }
    }
}
