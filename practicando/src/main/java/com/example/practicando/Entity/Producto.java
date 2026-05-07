package com.example.practicando.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * ENTIDAD PRINCIPAL — tabla que tiene CRUD completo.
 *
 * Cubre todos los tipos de campos que pueden aparecer en un lab:
 *   String, Integer, BigDecimal, LocalDate, Boolean, Enum-like (String)
 *   y relación @ManyToOne.
 *
 * ────────────────────────────────────────────────
 *  PARA ADAPTAR AL LAB:
 *   1. Renombrar la clase y @Table(name=...)
 *   2. Ajustar campos según la tabla SQL del lab
 *   3. Ajustar anotaciones de validación
 *   4. Si hay relación: cambiar tipo de 'categoria' por la entidad padre
 * ────────────────────────────────────────────────
 */
@Entity
@Table(name = "productos")
@Getter @Setter @NoArgsConstructor
public class Producto {

    // ── CLAVE PRIMARIA ──────────────────────────────────────────────
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // ── TEXTO CORTO OBLIGATORIO ─────────────────────────────────────
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150, message = "Máximo 150 caracteres")
    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    // ── TEXTO LARGO OPCIONAL ────────────────────────────────────────
    @Size(max = 255, message = "Máximo 255 caracteres")
    @Column(name = "descripcion")
    private String descripcion;

    // ── TEXTO CONTROLADO (estado/tipo): opciones fijas en el <select> ─
    @NotBlank(message = "Debes seleccionar un estado")
    @Column(name = "estado", length = 20)
    private String estado;   // Ej: "activo" | "inactivo" | "deprecado"

    // ── NÚMERO DECIMAL ──────────────────────────────────────────────
    // ATENCIÓN: si el user puede ingresar texto → configurar @InitBinder
    // o messages.properties para evitar NumberFormatException
    @Digits(integer = 10, fraction = 2, message = "Formato numérico inválido")
    @Positive(message = "El precio debe ser positivo")
    @Column(name = "precio", precision = 12, scale = 2)
    private BigDecimal precio;

    // ── NÚMERO ENTERO ───────────────────────────────────────────────
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Max(value = 32767, message = "Valor máximo: 32767")
    @Column(name = "stock")
    private Integer stock;

    // ── VERSIÓN / TEXTO CON FORMATO ─────────────────────────────────
    @Size(max = 20, message = "Máximo 20 caracteres")
    @Column(name = "version", length = 20)
    private String version;  // Ej: "v1.0", "2.4.1"

    // ── FECHA (asignada automáticamente al crear) ───────────────────
    // NO debe aparecer en el formulario de creación ni modificarse en edición.
    // En el controller: producto.setFechaRegistro(LocalDate.now());
    @Column(name = "fecha_registro")
    private LocalDate fechaRegistro;

    // ── RELACIÓN MUCHOS-A-UNO ───────────────────────────────────────
    // Un Producto pertenece a una Categoria.
    // La FK en la tabla productos es: categoria_id
    // En el <select> del formulario se usa: th:field="*{categoria.id}"
    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;
}
