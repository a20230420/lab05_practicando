package com.example.practicando.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * ENTIDAD PADRE — representa una tabla "de catálogo"
 * que otras entidades referencian mediante @ManyToOne.
 *
 * En el lab: podría ser Equipo, Categoria, Dueño, etc.
 *
 * ────────────────────────────────────────────────
 *  PARA ADAPTAR AL LAB:
 *   1. Renombrar la clase y @Table(name=...)
 *   2. Cambiar los campos según la tabla SQL
 * ────────────────────────────────────────────────
 */
@Entity
@Table(name = "categorias")
@Getter @Setter @NoArgsConstructor
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El nombre no puede estar vacío")
    @Size(max = 100, message = "Máximo 100 caracteres")
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Size(max = 50)
    @Column(name = "area", length = 50)
    private String area;  // Ej: "Backend", "Mobile", "Data"

    // Relación inversa: una categoría tiene muchos productos
    // fetch = LAZY = solo carga los productos si los pides explícitamente
    @OneToMany(mappedBy = "categoria", fetch = FetchType.LAZY)
    private List<Producto> productos;

    // Constructor rápido para testing
    public Categoria(String nombre) {
        this.nombre = nombre;
    }
}
