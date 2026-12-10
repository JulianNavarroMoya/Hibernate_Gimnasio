package com.cesur.dam.gimnasio.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Pago realizado por un socio. Muchos pagos pertenecen a un mismo socio.
 */
@Entity
@Table(name = "pago")
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "concepto", length = 100)
    private String concepto;

    @Column(name = "importe", nullable = false)
    private double importe;

    // Lado propietario de la relación: aquí está la columna socio_id
    @ManyToOne
    @JoinColumn(name = "socio_id", nullable = false)
    private Socio socio;

    // Constructor vacío obligatorio para Hibernate
    public Pago() {
    }

    public Pago(LocalDate fecha, String concepto, double importe, Socio socio) {
        this.fecha = fecha;
        this.concepto = concepto;
        this.importe = importe;
        this.socio = socio;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getConcepto() {
        return concepto;
    }

    public void setConcepto(String concepto) {
        this.concepto = concepto;
    }

    public double getImporte() {
        return importe;
    }

    public void setImporte(double importe) {
        this.importe = importe;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        this.socio = socio;
    }
}
