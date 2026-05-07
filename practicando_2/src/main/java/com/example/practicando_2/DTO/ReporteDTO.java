package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/*
 * DTO DE REPORTE — agrupa los resultados de las consultas @Query
 * para pasarlos juntos al HTML en vez de múltiples addAttribute.
 *
 * ADAPTAR AL LAB:
 *   - Cambiar los campos según lo que pida el reporte
 *   - Ej: maxEdad, minEdad, promedioEdad, total
 *   - Ej: maxPrecio, minPrecio, promedioPrecio, totalActivos
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ReporteDTO {

    private Integer edadMaxima;
    private Integer edadMinima;
    private Double  edadPromedio;   // Double porque AVG() devuelve decimal
    private Long    totalEstudiantes;
    private Long    totalActivos;
}
