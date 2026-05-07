package com.example.practicando_2.Controller;

import com.example.demo.dto.ReporteDTO;
import com.example.practicando_2.Entity.Estudiante;
import com.example.practicando_2.Repository.EstudianteRepository;
import com.example.practicando_2.Repository.CursoRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/*
 * CONTROLLER PRINCIPAL
 *
 * ADAPTAR AL LAB:
 *   - Cambiar @RequestMapping("/estudiantes") por la ruta del lab
 *   - Cambiar EstudianteRepository y CursoRepository por los del lab
 *   - Cambiar "estudiante" por el nombre del objeto en el lab
 *   - En guardar(): ajustar qué campos setear automáticamente
 */
@Controller
@RequestMapping("/estudiantes")
public class EstudianteController {

    @Autowired
    private EstudianteRepository estudianteRepo;

    @Autowired
    private CursoRepository cursoRepo; // ELIMINAR si no hay relación ManyToOne


    // ══════════════════════════════════════════════════════════
    // 1. LISTAR
    //    GET /estudiantes
    //    GET /estudiantes?criterio=nombre&valor=Juan
    // ══════════════════════════════════════════════════════════
    @GetMapping
    public String listar(
            @RequestParam(required = false) String criterio,
            @RequestParam(required = false) String valor,
            Model model) {

        List<Estudiante> lista;

        if (criterio == null || valor == null || valor.isBlank()) {
            lista = estudianteRepo.findAll();
        } else {
            lista = switch (criterio) {
                case "nombre" -> estudianteRepo.findByNombreContainingIgnoreCase(valor);
                case "estado" -> estudianteRepo.findByEstado(valor);
                // ADAPTAR: agregar más cases según los campos del lab
                default       -> estudianteRepo.findAll();
            };
        }

        model.addAttribute("lista", lista);
        model.addAttribute("criterio", criterio);
        model.addAttribute("valor", valor);
        return "estudiantes/lista";
    }


    // ══════════════════════════════════════════════════════════
    // 2. FORMULARIO NUEVO
    //    GET /estudiantes/nuevo
    // ══════════════════════════════════════════════════════════
    @GetMapping("/nuevo")
    public String nuevo(
            @ModelAttribute("estudiante") Estudiante estudiante,
            Model model) {

        model.addAttribute("cursos", cursoRepo.findAll()); // para el <select>
        return "estudiantes/formulario";
    }


    // ══════════════════════════════════════════════════════════
    // 3. FORMULARIO EDITAR
    //    GET /estudiantes/editar/{id}
    // ══════════════════════════════════════════════════════════
    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Integer id,
            @ModelAttribute("estudiante") Estudiante estudiante,
            Model model,
            RedirectAttributes ra) {

        Optional<Estudiante> opt = estudianteRepo.findById(id);

        if (opt.isEmpty()) {
            ra.addFlashAttribute("error", "Estudiante no encontrado.");
            return "redirect:/estudiantes";
        }

        model.addAttribute("estudiante", opt.get()); // sobreescribe el objeto vacío
        model.addAttribute("cursos", cursoRepo.findAll());
        return "estudiantes/formulario"; // mismo HTML que nuevo
    }


    // ══════════════════════════════════════════════════════════
    // 4. GUARDAR (CREAR o EDITAR)
    //    POST /estudiantes/guardar
    //
    //    id == null → INSERT (nuevo)
    //    id != null → UPDATE (editar)
    // ══════════════════════════════════════════════════════════
    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("estudiante") Estudiante estudiante,
            BindingResult br,          // SIEMPRE justo después de @Valid
            Model model,
            RedirectAttributes ra) {

        if (br.hasErrors()) {
            model.addAttribute("cursos", cursoRepo.findAll()); // recargar el <select>
            return "estudiantes/formulario";
        }

        if (estudiante.getId() == null) {
            // NUEVO: asignar campos automáticos
            estudiante.setFechaRegistro(LocalDate.now());
            estudianteRepo.save(estudiante);
            ra.addFlashAttribute("exito", "Estudiante registrado correctamente.");
        } else {
            // EDITAR: recuperar y conservar fecha original
            Estudiante original = estudianteRepo.findById(estudiante.getId()).orElseThrow();
            estudiante.setFechaRegistro(original.getFechaRegistro());
            estudianteRepo.save(estudiante);
            ra.addFlashAttribute("exito", "Estudiante actualizado correctamente.");
        }

        return "redirect:/estudiantes";
    }


    // ══════════════════════════════════════════════════════════
    // 5. DETALLE CON FILTRO
    //    GET /estudiantes/{id}
    //    GET /estudiantes/{id}?filtro=activo
    // ══════════════════════════════════════════════════════════
    @GetMapping("/{id}")
    public String detalle(
            @PathVariable Integer id,
            @RequestParam(required = false) String filtro,
            Model model,
            RedirectAttributes ra) {

        Optional<Estudiante> opt = estudianteRepo.findById(id);
        if (opt.isEmpty()) {
            ra.addFlashAttribute("error", "Estudiante no encontrado.");
            return "redirect:/estudiantes";
        }

        // Compañeros del mismo curso, filtrados por estado si viene el parámetro
        Estudiante estudiante = opt.get();
        List<Estudiante> companeros;

        if (filtro != null && !filtro.isBlank() && estudiante.getCurso() != null) {
            companeros = estudianteRepo.findByCurso_Id(estudiante.getCurso().getId())
                    .stream()
                    .filter(e -> e.getEstado().equals(filtro) && !e.getId().equals(id))
                    .toList();
        } else if (estudiante.getCurso() != null) {
            companeros = estudianteRepo.findByCurso_Id(estudiante.getCurso().getId())
                    .stream()
                    .filter(e -> !e.getId().equals(id))
                    .toList();
        } else {
            companeros = List.of();
        }

        model.addAttribute("estudiante", estudiante);
        model.addAttribute("companeros", companeros);
        model.addAttribute("filtroActual", filtro);
        return "estudiantes/detalle";
    }


    // ══════════════════════════════════════════════════════════
    // 6. REPORTE
    //    GET /estudiantes/reporte
    // ══════════════════════════════════════════════════════════
    @GetMapping("/reporte")
    public String reporte(Model model) {
        // Usar DTO para agrupar todos los datos del reporte
        ReporteDTO reporte = new ReporteDTO(
            estudianteRepo.obtenerEdadMaxima(),
            estudianteRepo.obtenerEdadMinima(),
            estudianteRepo.obtenerEdadPromedio(),
            estudianteRepo.count(),
            estudianteRepo.contarPorEstado("activo")
        );
        model.addAttribute("reporte", reporte);
        return "estudiantes/reporte";
    }
}
