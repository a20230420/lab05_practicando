package com.example.practicando.Controller;

import com.example.practicando.DTO.ReporteDTO;
import com.example.practicando.Entity.Categoria;
import com.example.practicando.Entity.Producto;
import com.example.practicando.Repository.CategoriaRepository;
import com.example.practicando.Repository.ProductoRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.beans.PropertyEditorSupport;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * CONTROLADOR COMPLETO — cubre todos los patrones de los laboratorios GTICS.
 *
 *  RUTAS IMPLEMENTADAS:
 *   GET  /productos            → lista con búsqueda y filtros
 *   GET  /productos/nuevo      → formulario de creación
 *   GET  /productos/editar/{id}→ formulario de edición con datos precargados
 *   POST /productos/guardar    → guarda creación o edición
 *   GET  /productos/{id}       → detalle + filtro de sub-elementos
 *   GET  /productos/reporte    → reporte con agregaciones
 *
 * ── PARA ADAPTAR: reemplazar "Producto"/"productos" por la entidad del lab ──
 */
@Controller
@RequestMapping("/productos")
public class ProductoController {

    @Autowired private ProductoRepository productoRepo;
    @Autowired private CategoriaRepository categoriaRepo;

    // ═══════════════════════════════════════════════════════════════
    // 1. LISTADO CON BÚSQUEDA Y FILTROS
    //    GET /productos
    //    GET /productos?criterio=nombre&valor=laptop
    //    GET /productos?criterio=estado&valor=activo
    // ═══════════════════════════════════════════════════════════════
    @GetMapping
    public String listar(
            @RequestParam(required = false) String criterio,
            @RequestParam(required = false) String valor,
            Model model) {

        List<Producto> lista;

        if (criterio == null || valor == null || valor.isBlank()) {
            // Sin filtro → mostrar todos
            lista = productoRepo.findAll();
        } else {
            // Aplicar filtro según criterio elegido en el <select>
            lista = switch (criterio) {
                case "nombre"      -> productoRepo.findByNombreContainingIgnoreCase(valor);
                case "estado"      -> productoRepo.findByEstado(valor);
                case "descripcion" -> productoRepo.findByDescripcionContainingIgnoreCase(valor);
                default            -> productoRepo.findAll();
            };
        }

        model.addAttribute("lista", lista);
        model.addAttribute("criterio", criterio);    // para mantener selección en el <select>
        model.addAttribute("valor", valor);           // para mantener texto en el input
        return "productos/lista";
    }

    // ═══════════════════════════════════════════════════════════════
    // 2. FORMULARIO NUEVO
    //    GET /productos/nuevo
    //
    //    @ModelAttribute("producto") crea un objeto vacío y lo pone
    //    en el Model automáticamente → el formulario no tiene que
    //    preocuparse de si el objeto existe.
    // ═══════════════════════════════════════════════════════════════
    @GetMapping("/nuevo")
    public String formularioNuevo(@ModelAttribute("producto") Producto producto, Model model) {
        model.addAttribute("categorias", categoriaRepo.findAll());
        model.addAttribute("modoEdicion", false);
        return "productos/formulario";
    }

    // ═══════════════════════════════════════════════════════════════
    // 3. FORMULARIO EDICIÓN
    //    GET /productos/editar/{id}
    //
    //    Si el ID no existe → redirect al listado con mensaje de error.
    //    Si existe → sobreescribir el ModelAttribute con los datos reales.
    // ═══════════════════════════════════════════════════════════════
    @GetMapping("/editar/{id}")
    public String formularioEdicion(
            @PathVariable Integer id,
            @ModelAttribute("producto") Producto producto,
            Model model,
            RedirectAttributes ra) {

        Optional<Producto> opt = productoRepo.findById(id);

        if (opt.isEmpty()) {
            ra.addFlashAttribute("error", "Producto con ID " + id + " no encontrado.");
            return "redirect:/productos";
        }

        // Sobreescribir el objeto vacío del ModelAttribute con el real de la BD
        model.addAttribute("producto", opt.get());
        model.addAttribute("categorias", categoriaRepo.findAll());
        model.addAttribute("modoEdicion", true);
        return "productos/formulario";
    }

    // ═══════════════════════════════════════════════════════════════
    // 4. GUARDAR / ACTUALIZAR
    //    POST /productos/guardar
    //
    //    REGLA: BindingResult SIEMPRE inmediatamente después de @Valid.
    //    Si hay errores → volver al formulario (los datos se conservan
    //    gracias a @ModelAttribute).
    // ═══════════════════════════════════════════════════════════════
    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("producto") Producto producto,
            BindingResult bindingResult,          // ← SIEMPRE AQUÍ, después de @Valid
            Model model,
            RedirectAttributes ra) {

        if (bindingResult.hasErrors()) {
            // Volver al formulario con los datos del usuario intactos
            model.addAttribute("categorias", categoriaRepo.findAll());
            model.addAttribute("modoEdicion", producto.getId() != null);
            return "productos/formulario";
        }

        boolean esNuevo = (producto.getId() == null);

        if (esNuevo) {
            // Asignar fecha automáticamente (NO viene del formulario)
            producto.setFechaRegistro(LocalDate.now());
            productoRepo.save(producto);
            ra.addFlashAttribute("exito", "Producto registrado exitosamente.");
        } else {
            // Edición: conservar la fecha original (el lab siempre pide esto)
            Producto original = productoRepo.findById(producto.getId()).orElseThrow();
            producto.setFechaRegistro(original.getFechaRegistro());
            productoRepo.save(producto);
            ra.addFlashAttribute("exito", "Producto actualizado correctamente.");
        }

        return "redirect:/productos";
    }

    // ═══════════════════════════════════════════════════════════════
    // 5. DETALLE + FILTRO DE SUB-ELEMENTOS
    //    GET /productos/{id}
    //    GET /productos/{id}?filtro=GET       ← parámetro opcional
    //
    //    Patrón del Lab 4 Ejercicio 2: mostrar detalle de una entidad
    //    + listar sus sub-elementos con filtro por método HTTP u otro.
    // ═══════════════════════════════════════════════════════════════
    @GetMapping("/{id}")
    public String detalle(
            @PathVariable Integer id,
            @RequestParam(required = false) String filtro,  // parámetro opcional
            Model model,
            RedirectAttributes ra) {

        Optional<Producto> opt = productoRepo.findById(id);
        if (opt.isEmpty()) {
            ra.addFlashAttribute("error", "Producto no encontrado.");
            return "redirect:/productos";
        }

        Producto producto = opt.get();
        model.addAttribute("producto", producto);
        model.addAttribute("filtroActual", filtro);

        // Si la entidad tuviera sub-elementos (ej: endpoints de una API),
        // aquí se filtrarían. Por ahora mostramos todos los de la categoría.
        List<Producto> relacionados;
        if (filtro != null && !filtro.isBlank()) {
            relacionados = productoRepo.findByCategoria_Id(
                producto.getCategoria() != null ? producto.getCategoria().getId() : -1
            );
        } else {
            relacionados = List.of(); // vacío si no aplica
        }
        model.addAttribute("relacionados", relacionados);

        return "productos/detalle";
    }

    // ═══════════════════════════════════════════════════════════════
    // 6. REPORTE CON AGREGACIONES
    //    GET /productos/reporte
    //    Lab 2 - Pregunta 6
    // ═══════════════════════════════════════════════════════════════
    @GetMapping("/reporte")
    public String reporte(Model model) {
        ReporteDTO reporte = new ReporteDTO(
            productoRepo.obtenerStockMaximo(),
            productoRepo.obtenerStockMinimo(),
            productoRepo.obtenerStockPromedio(),
            productoRepo.count(),
            productoRepo.contarPorEstado("activo"),
            productoRepo.contarPorEstado("inactivo")
        );
        model.addAttribute("reporte", reporte);
        return "productos/reporte";
    }

    // ═══════════════════════════════════════════════════════════════
    // 7. @InitBinder — SOLUCIÓN AL ERROR DE DATABINDING
    //    Cuando el usuario escribe texto en un campo numérico,
    //    Spring lanza NumberFormatException antes de llegar a @Valid.
    //    @InitBinder lo captura y asigna null → activa @NotNull/@Positive.
    //
    //    Alternativa: usar messages.properties (más simple).
    // ═══════════════════════════════════════════════════════════════
    @InitBinder("producto")
    public void initBinder(WebDataBinder binder) {

        // Editor para BigDecimal (precio, monto, etc.)
        PropertyEditorSupport bigDecimalEditor = new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                if (text == null || text.isBlank()) { setValue(null); return; }
                try   { setValue(new BigDecimal(text.trim())); }
                catch (NumberFormatException e) { setValue(null); }
            }
        };

        // Editor para Integer (stock, edad, cantidad, etc.)
        PropertyEditorSupport integerEditor = new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                if (text == null || text.isBlank()) { setValue(null); return; }
                try   { setValue(Integer.parseInt(text.trim())); }
                catch (NumberFormatException e) { setValue(null); }
            }
        };

        // Registrar un editor por cada campo numérico del formulario
        binder.registerCustomEditor(BigDecimal.class, "precio", bigDecimalEditor);
        binder.registerCustomEditor(Integer.class,    "stock",  integerEditor);
    }
}
