package com.example.practicando_2.Repository;

import com.example.practicando_2.Entity.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/*
 * REPOSITORIO PRINCIPAL — todos los patrones que pueden pedir
 *
 * ADAPTAR AL LAB:
 *   - Cambiar Estudiante por la entidad principal
 *   - Cambiar los nombres de campo (nombre, estado, edad...)
 *   - Agregar o quitar métodos según lo que pida el lab
 */
@Repository
public interface EstudianteRepository extends JpaRepository<Estudiante, Integer> {

    // ══════════════════════════════════════════════════════════
    // QUERY METHODS — Spring genera el SQL por el nombre
    // ══════════════════════════════════════════════════════════

    // Buscar por texto (LIKE %valor%)
    List<Estudiante> findByNombreContainingIgnoreCase(String nombre);

    // Buscar por campo exacto
    List<Estudiante> findByEstado(String estado);

    // Buscar por relación (estudiantes de un curso)
    List<Estudiante> findByCurso_Id(Integer cursoId);

    // ══════════════════════════════════════════════════════════
    // @Query JPQL — para reportes (MAX, MIN, AVG, COUNT)
    // Usa nombres de CLASES y ATRIBUTOS Java (no SQL)
    // ══════════════════════════════════════════════════════════

    @Query("SELECT MAX(e.edad) FROM Estudiante e")
    Integer obtenerEdadMaxima();

    @Query("SELECT MIN(e.edad) FROM Estudiante e")
    Integer obtenerEdadMinima();

    @Query("SELECT AVG(e.edad) FROM Estudiante e")
    Double obtenerEdadPromedio();

    @Query("SELECT COUNT(e) FROM Estudiante e WHERE e.estado = :estado")
    Long contarPorEstado(@Param("estado") String estado);

    // ══════════════════════════════════════════════════════════
    // @Modifying — para UPDATE personalizado (Lab 2 Pregunta 5)
    // SIEMPRE necesita @Modifying + @Transactional
    // ══════════════════════════════════════════════════════════

    @Modifying
    @Transactional
    @Query("UPDATE Estudiante e SET e.nombre = :nombre, e.estado = :estado, e.edad = :edad WHERE e.id = :id")
    void actualizarEstudiante(@Param("id") Integer id,
                              @Param("nombre") String nombre,
                              @Param("estado") String estado,
                              @Param("edad") Integer edad);
}
