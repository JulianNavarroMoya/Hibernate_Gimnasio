package com.cesur.dam.gimnasio.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Socio del gimnasio. Un socio tiene muchos pagos (relación 1 a N).
 */
@Entity
@Table(name = "socio")
@Getter
@Setter
@NoArgsConstructor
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

    public Socio(String nombre, String plan, String telefono) {
        this.nombre = nombre;
        this.plan = plan;
        this.telefono = telefono;
    }
}
