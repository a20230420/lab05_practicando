package com.example.practicando.Repository;

import com.example.practicando.Entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * REPOSITORIO PRINCIPAL — contiene TODOS los patrones que aparecen en labs.
 *
 * ══════════════════════════════════════════════════════════════════
 *  SECCIÓN A: QUERY METHODS  (Lab 2, Lab 4)
 *  Spring genera el SQL automáticamente por el nombre del método.
 *  Patrón: findBy + Campo + Condición
 * ══════════════════════════════════════════════════════════════════
 *
 *  findByX(val)                → WHERE x = val
 *  findByXContaining(val)      → WHERE x LIKE %val%
 *  findByXContainingIgnoreCase → igual pero case-insensitive
 *  findByXAndY(v1,v2)          → WHERE x=v1 AND y=v2
 *  findByXOrY(v1,v2)           → WHERE x=v1 OR y=v2
 *  findByXOrderByYAsc          → ORDER BY y ASC
 *  findByCategoria_Id(id)      → JOIN por relación ManyToOne
 *
 * ══════════════════════════════════════════════════════════════════
 *  SECCIÓN B: @Query JPQL  (cuando el nombre del método sería muy largo)
 *  Usa nombres de CLASES y ATRIBUTOS Java (no tablas SQL)
 * ══════════════════════════════════════════════════════════════════
 *
 * ══════════════════════════════════════════════════════════════════
 *  SECCIÓN C: @Query + @Modifying  (actualizaciones personalizadas)
 *  Siempre necesita @Transactional
 * ══════════════════════════════════════════════════════════════════
 *
 * ── PARA ADAPTAR: cambiar Producto por la entidad del lab ──
 */
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    // ─────────────────────────────────────────────────────────────
    // A1. Búsquedas simples (Lab 2 - Pregunta 3)
    // ─────────────────────────────────────────────────────────────

    List<Producto> findByEstado(String estado);

    List<Producto> findByNombreContainingIgnoreCase(String texto);

    List<Producto> findByDescripcionContainingIgnoreCase(String texto);

    // Filtro combinado: estado + texto en nombre
    List<Producto> findByEstadoAndNombreContainingIgnoreCase(String estado, String nombre);

    // Por relación: todos los productos de una categoría
    // Nota: el campo es "categoria" (objeto), no "categoriaId"
    List<Producto> findByCategoria_Id(Integer categoriaId);

    // Por versión (útil en Lab 4 - APIs)
    List<Producto> findByVersion(String version);

    // ─────────────────────────────────────────────────────────────
    // A2. Con ordenamiento
    // ─────────────────────────────────────────────────────────────

    List<Producto> findAllByOrderByNombreAsc();
    List<Producto> findByEstadoOrderByFechaRegistroDesc(String estado);

    // ─────────────────────────────────────────────────────────────
    // B1. Consultas JPQL para filtros complejos
    // ─────────────────────────────────────────────────────────────

    // Filtro por método HTTP o criterio dinámico (Lab 4 - Ejercicio 2)
    @Query("SELECT p FROM Producto p WHERE p.categoria.id = :catId AND (:filtro IS NULL OR p.estado = :filtro)")
    List<Producto> buscarPorCategoriaYFiltro(@Param("catId") Integer catId,
                                              @Param("filtro") String filtro);

    // Buscar por criterio flexible (usado en buscadores multi-filtro)
    @Query("SELECT p FROM Producto p WHERE " +
           "(:nombre IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%',:nombre,'%'))) AND " +
           "(:estado IS NULL OR p.estado = :estado)")
    List<Producto> buscarConFiltros(@Param("nombre") String nombre,
                                    @Param("estado") String estado);

    // ─────────────────────────────────────────────────────────────
    // B2. Consultas de agregación — REPORTES (Lab 2 - Pregunta 6)
    // ─────────────────────────────────────────────────────────────

    @Query("SELECT MAX(p.stock) FROM Producto p")
    Integer obtenerStockMaximo();

    @Query("SELECT MIN(p.stock) FROM Producto p")
    Integer obtenerStockMinimo();

    @Query("SELECT AVG(p.stock) FROM Producto p")
    Double obtenerStockPromedio();

    @Query("SELECT MAX(p.precio) FROM Producto p")
    BigDecimal obtenerPrecioMaximo();

    @Query("SELECT MIN(p.precio) FROM Producto p")
    BigDecimal obtenerPrecioMinimo();

    @Query("SELECT AVG(p.precio) FROM Producto p")
    Double obtenerPrecioPromedio();

    @Query("SELECT COUNT(p) FROM Producto p WHERE p.estado = :estado")
    Long contarPorEstado(@Param("estado") String estado);

    // ─────────────────────────────────────────────────────────────
    // C. Actualizaciones personalizadas (Lab 2 - Pregunta 5)
    // @Modifying + @Transactional son OBLIGATORIOS para UPDATE/DELETE
    // ─────────────────────────────────────────────────────────────

    @Modifying
    @Transactional
    @Query("UPDATE Producto p SET " +
           "p.nombre = :nombre, " +
           "p.descripcion = :descripcion, " +
           "p.precio = :precio, " +
           "p.stock = :stock, " +
           "p.estado = :estado, " +
           "p.version = :version " +
           "WHERE p.id = :id")
    void actualizarProducto(@Param("id") Integer id,
                            @Param("nombre") String nombre,
                            @Param("descripcion") String descripcion,
                            @Param("precio") BigDecimal precio,
                            @Param("stock") Integer stock,
                            @Param("estado") String estado,
                            @Param("version") String version);

    // Cambiar solo el estado (útil para activar/desactivar)
    @Modifying
    @Transactional
    @Query("UPDATE Producto p SET p.estado = :estado WHERE p.id = :id")
    void cambiarEstado(@Param("id") Integer id, @Param("estado") String estado);
}
