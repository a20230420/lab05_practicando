package com.example.practicando_2.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/*
 * TABLA PRINCIPAL — la que tiene el CRUD completo
 *
 * ADAPTAR AL LAB:
 *   - Renombrar clase: Estudiante → Mascota, Api, Empleado...
 *   - Cambiar @Table(name="estudiantes") por el nombre real
 *   - Cambiar los campos según las columnas del SQL
 *   - Ajustar mensajes de @NotBlank, @Size, etc.
 *
 * TIPOS DISPONIBLES (descomenta los que necesites):
 *   String    → VARCHAR en SQL
 *   Integer   → INT en SQL
 *   BigDecimal→ DECIMAL en SQL
 *   LocalDate → DATE en SQL
 *   Boolean   → TINYINT(1) en SQL
 */
@Entity
@Table(name = "estudiantes")
@Getter @Setter @NoArgsConstructor
public class Estudiante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // ── String obligatorio ────────────────────────────────────
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "Máximo 100 caracteres")
    @Column(name = "nombre")
    private String nombre;

    // ── String opcional ───────────────────────────────────────
    @Column(name = "apellido")
    private String apellido;

    // ── String con opciones fijas → usa un <select> en el form ─
    @NotBlank(message = "Selecciona un estado")
    @Column(name = "estado")
    private String estado; // "activo" | "inactivo" | "graduado"

    // ── Número entero ─────────────────────────────────────────
    @Min(value = 16, message = "La edad mínima es 16")
    @Max(value = 80, message = "La edad máxima es 80")
    @Column(name = "edad")
    private Integer edad;

    // ── Número decimal ────────────────────────────────────────
    // En el HTML usar type="text" (no type="number")
    @Digits(integer = 2, fraction = 2, message = "Formato inválido (ej: 15.50)")
    @Column(name = "promedio")
    private BigDecimal promedio;

    // ── Fecha asignada automáticamente — NO va en el formulario ─
    // En el controller: estudiante.setFechaRegistro(LocalDate.now())
    @Column(name = "fecha_registro")
    private LocalDate fechaRegistro;

    // ── Relación ManyToOne → FK a la tabla padre ──────────────
    // ADAPTAR: cambiar Curso por la entidad padre del lab
    // ELIMINAR si el lab no tiene relación entre tablas
    @ManyToOne
    @JoinColumn(name = "curso_id")
    private Curso curso;
}
