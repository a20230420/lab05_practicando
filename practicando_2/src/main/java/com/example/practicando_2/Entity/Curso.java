package com.example.practicando_2.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/*
 * TABLA PADRE — la que se carga en el <select> del formulario
 *
 * ADAPTAR AL LAB:
 *   - Renombrar clase: Curso → Equipo, Carrera, Departamento...
 *   - Cambiar @Table(name="cursos") por el nombre real de la tabla
 *   - Cambiar los campos según las columnas del SQL
 */
@Entity
@Table(name = "cursos")
@Getter @Setter @NoArgsConstructor
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "codigo")
    private String codigo;
}
