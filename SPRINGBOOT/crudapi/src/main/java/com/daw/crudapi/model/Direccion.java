package com.daw.crudapi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
// Lombok genera los métodos de acceso de los atributos.
@Getter
@Setter
// Lombok incluye los atributos en el texto descriptivo de la entidad.
@ToString
// Permite crear direcciones indicando todos sus campos en el constructor.
@AllArgsConstructor
// Genera el constructor vacío necesario para JPA.
@NoArgsConstructor
public class Direccion {

    @Id
    // El identificador se genera automáticamente en la base de datos.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String calle;

    @Column(nullable = false)
    private String numero;

    @Column(nullable = false)
    private String ciudad;

    @Column(nullable = false)
    private String codigoPostal;

    // Relación muchos-a-uno: varias direcciones pueden pertenecer a un cliente.
    @ManyToOne
    // Guarda la clave foránea cliente_id y impide direcciones sin cliente.
    @ToString.Exclude
    @JoinColumn( name = "cliente_id", nullable = false)
    private Cliente cliente;

}
