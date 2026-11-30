package com.daw.crudapi.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
// Genera automáticamente getters y setters para los atributos.
@Getter
@Setter
// Permite mostrar los datos de la entidad como texto.
@ToString
// Genera un constructor vacío requerido por JPA.
@NoArgsConstructor
// Define la tabla y crea un índice sobre el email.
@Table(indexes = @Index(name = "idx_email", columnList = "email"))
public class Cliente {
    @Id
    // Genera el identificador automáticamente mediante una columna identity.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Campo obligatorio de la tabla.
    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellidos;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = true)
    private int edad;

    @Column(nullable = false)
    private String telefono;

    // Relación uno-a-muchos: cada dirección conserva la referencia a su cliente.
    @ToString.Exclude
    @OneToMany(cascade=CascadeType.REMOVE,mappedBy = "cliente", orphanRemoval = true)
    private List<Direccion> direcciones = new ArrayList<>();

    public void addDireccion(Direccion direccion) {
        // Le decimos que la direccion pertenece a este cliente
        direccion.setCliente(this);
        // Añadimos la direccion a la lista de direcciones del cliente
        direcciones.add(direccion);

    }

    @ToString.Exclude
    @OneToMany(cascade=CascadeType.REMOVE,mappedBy = "cliente", orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Pedido> pedidos = new ArrayList<>();

    /**
     * Funcion para añadir correctamente un pedido a este cliente
     * 
     * @param pedido
     */
    public void addPedido(Pedido pedido) {
        // Añadimos el pedido a la lista de pedidos del cliente
        pedidos.add(pedido);
        // Le decimos que el pedido pertenece a este cliente
        pedido.setCliente(this);
    }

}
