package com.cesur.dam.gimnasio.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Socio del gimnasio. Un socio tiene muchos pagos (relación 1 a N).
 */
@Entity
@Table(name = "socio")
public class Socio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nombre", nullable = false, length = 80)
    private String nombre;

    @Column(name = "plan", nullable = false, length = 20)
    private String plan;

    @Column(name = "telefono", length = 20)
    private String telefono;

    // Un socio tiene muchos pagos. cascade: si se guarda el socio, se guardan sus pagos.
    @OneToMany(mappedBy = "socio", cascade = CascadeType.ALL)
    private List<Pago> pagos = new ArrayList<>();

    // Constructor vacío obligatorio para Hibernate
    public Socio() {
    }

    public Socio(String nombre, String plan, String telefono) {
        this.nombre = nombre;
        this.plan = plan;
        this.telefono = telefono;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getPlan() {
        return plan;
    }

    public void setPlan(String plan) {
        this.plan = plan;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public List<Pago> getPagos() {
        return pagos;
    }

    public void setPagos(List<Pago> pagos) {
        this.pagos = pagos;
    }
}
