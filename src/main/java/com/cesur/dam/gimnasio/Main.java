package com.cesur.dam.gimnasio;

import com.cesur.dam.gimnasio.model.Pago;
import com.cesur.dam.gimnasio.model.Socio;
import com.cesur.dam.gimnasio.service.HibernateService;

import java.time.LocalDate;

/**
 * Clase principal desde la que se prueban las historias H1 a H5.
 */
public class Main {

    public static void main(String[] args) {
        HibernateService servicio = null;
        try {
            servicio = new HibernateService();

            // H1: guardar un socio nuevo con dos pagos en una sola operación
            Socio socio = new Socio("Ana Pérez", "mensual", "600111222");
            Pago pago1 = new Pago(LocalDate.of(2026, 1, 10), "Cuota enero", 35.00, socio);
            Pago pago2 = new Pago(LocalDate.of(2026, 2, 10), "Cuota febrero", 35.00, socio);
            socio.getPagos().add(pago1);
            socio.getPagos().add(pago2);

            servicio.guardarSocioConPagos(socio);

            System.out.println("H1: socio guardado con id " + socio.getId()
                    + " y " + socio.getPagos().size() + " pagos.");
            for (Pago pago : socio.getPagos()) {
                System.out.println("   Pago id " + pago.getId() + ": " + pago.getConcepto()
                        + " (" + pago.getImporte() + " €)");
            }

            // H2: ficha completa del socio con todos sus pagos
            Socio ficha = servicio.buscarFichaCompleta(socio.getId());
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
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("Error: " + e.getMessage());
        } finally {
            if (servicio != null) {
                servicio.cerrar();
            }
        }
    }
}
