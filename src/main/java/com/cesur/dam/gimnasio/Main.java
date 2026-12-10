package com.cesur.dam.gimnasio;

import com.cesur.dam.gimnasio.model.Pago;
import com.cesur.dam.gimnasio.model.Socio;
import com.cesur.dam.gimnasio.service.HibernateService;

import java.time.LocalDate;
import java.util.List;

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
            Pago pago2 = new Pago(LocalDate.of(2026, 2, 10), "Cuota febrero", 45.00, socio);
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

            // H3: crear otro socio y moverle un pago del primero
            Socio socioDestino = new Socio("Luis Gómez", "anual", "600333444");
            servicio.guardarSocioConPagos(socioDestino);

            Pago pagoMovido = socio.getPagos().get(0);
            boolean movido = servicio.moverPago(pagoMovido.getId(), socioDestino.getId());
            System.out.println("H3: pago " + pagoMovido.getId() + " movido a "
                    + socioDestino.getNombre() + ": " + movido);
            System.out.println("   " + pagoMovido.getFecha() + " - " + pagoMovido.getConcepto()
                    + " - " + pagoMovido.getImporte() + " €");

            // Si el pago o el socio de destino no existen, no cambia nada
            System.out.println("H3: mover un pago inexistente devuelve "
                    + servicio.moverPago(999999, socioDestino.getId()));
            System.out.println("H3: mover a un socio inexistente devuelve "
                    + servicio.moverPago(pagoMovido.getId(), 999999));

            // Comprobar el resultado consultando las dos fichas
            Socio fichaOrigen = servicio.buscarFichaCompleta(socio.getId());
            Socio fichaDestino = servicio.buscarFichaCompleta(socioDestino.getId());
            System.out.println("H3: " + fichaOrigen.getNombre() + " tiene ahora estos pagos: "
                    + fichaOrigen.getPagos().size());
            System.out.println("H3: " + fichaDestino.getNombre() + " tiene ahora estos pagos: "
                    + fichaDestino.getPagos().size());

            // H4: pagos que superan un importe mínimo, de mayor a menor
            double importeMinimo = 30.00;
            List<Pago> pagosAltos = servicio.pagosAltos(importeMinimo);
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
            boolean eliminado = servicio.eliminarPago(idPagoEliminar);
            System.out.println("H5: pago " + idPagoEliminar + " eliminado: " + eliminado);

            // Comprobar en la base de datos que ya no queda ese pago
            Socio fichaSinPago = servicio.buscarFichaCompleta(socio.getId());
            System.out.println("H5: " + fichaSinPago.getNombre() + " tiene ahora estos pagos: "
                    + fichaSinPago.getPagos().size());
            System.out.println("H5: eliminar un pago inexistente devuelve "
                    + servicio.eliminarPago(999999));
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("Error: " + e.getMessage());
        } finally {
            if (servicio != null) {
                servicio.cerrar();
            }
        }
    }
}
