package com.example.practicando.DTO;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * DTO DE REPORTE — agrupa los datos de agregación para la vista.
 *
 * Se usa en el controller para pasar los resultados de las
 * consultas @Query al modelo de Thymeleaf.
 *
 * ── PARA ADAPTAR: cambiar los campos según lo que pida el lab ──
 * Ej. Lab 2 Pregunta 6: maxEdad, minEdad, promedioEdad, total
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ReporteDTO {

    private Integer stockMaximo;
    private Integer stockMinimo;
    private Double  stockPromedio;
    private Long    totalProductos;
    private Long    totalActivos;
    private Long    totalInactivos;
}
