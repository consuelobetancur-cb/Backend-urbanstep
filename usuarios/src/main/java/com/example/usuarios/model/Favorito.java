/** Representa los datos del dominio y sus relaciones con la base de datos. */
package com.example.usuarios.model;

import jakarta.persistence.*;

/** Representa los datos del dominio y sus relaciones con la base de datos. */
@Entity
@Table(
    name = "favoritos",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_usuario_producto_favorito",
        columnNames = {"usuario_id", "producto_id"}
    )
)
public class Favorito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public Favorito() {
    }

    /** Inicializa el objeto con las dependencias o los valores recibidos. */
    public Favorito(Usuario usuario, Long productoId) {
        this.usuario = usuario;
        this.productoId = productoId;
    }

    /** Devuelve el valor de id. */
    public Long getId() {
        return id;
    }

    /** Lee los datos del usuario guardados en el navegador. */
    public Usuario getUsuario() {
        return usuario;
    }

    /** Asigna el valor de usuario. */
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    /** Devuelve el valor de producto id. */
    public Long getProductoId() {
        return productoId;
    }

    /** Asigna el valor de producto id. */
    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }
}
