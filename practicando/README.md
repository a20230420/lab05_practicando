# GTICS_LAB_MODELO — Proyecto Base Spring Boot

Proyecto modelo para los laboratorios del curso **Gestión de Servicios de TICs (GTICS)**.  
Stack: **Spring Boot 3.2 · Thymeleaf · Spring Data JPA · MySQL · Bootstrap 5**

---

## ¿Cómo usar este proyecto para un lab nuevo?

### Paso 1 — Clonar y configurar la BD
```bash
git clone https://github.com/TU_USUARIO/GTICS_LAB_MODELO.git
cd GTICS_LAB_MODELO
```
1. Ejecuta `database/gtics_lab_modelo.sql` en MySQL Workbench o DBeaver.
2. Edita `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/NOMBRE_BD_DEL_LAB?serverTimezone=America/Lima&...
   spring.datasource.username=root
   spring.datasource.password=TU_CONTRASEÑA
   ```

### Paso 2 — Adaptar la entidad
En `entity/Producto.java`:
- Renombrar la clase y `@Table(name="...")`  
- Cambiar los campos según la tabla SQL del lab  
- Ajustar las anotaciones de validación

### Paso 3 — Adaptar el repositorio
En `repository/ProductoRepository.java`:
- Cambiar el tipo de `JpaRepository<Producto, Integer>` por tu nueva entidad  
- Ajustar los query methods al nombre de los campos

### Paso 4 — Adaptar el controlador
En `controller/ProductoController.java`:
- Cambiar `@RequestMapping("/productos")` por la ruta del lab  
- Cambiar las inyecciones de `ProductoRepository` y `CategoriaRepository`  
- Ajustar el `@InitBinder` a los campos numéricos de tu entidad

### Paso 5 — Adaptar los HTMLs
En `templates/productos/`:
- Cambiar los campos del formulario en `formulario.html`  
- Cambiar las columnas de la tabla en `lista.html`  
- Ajustar las métricas en `reporte.html`

---

## Estructura del proyecto

```
src/main/
├── java/com/example/demo/
│   ├── DemoApplication.java          ← clase principal (no tocar)
│   ├── entity/
│   │   ├── Categoria.java            ← entidad padre (equipo, dueño, etc.)
│   │   └── Producto.java             ← entidad principal del CRUD
│   ├── repository/
│   │   ├── CategoriaRepository.java
│   │   └── ProductoRepository.java   ← todos los patrones de queries
│   ├── controller/
│   │   ├── InicioController.java     ← ruta raíz "/"
│   │   └── ProductoController.java   ← CRUD completo + reporte
│   └── dto/
│       └── ReporteDTO.java           ← datos de agregación para la vista
└── resources/
    ├── application.properties        ← configuración BD y servidor
    ├── messages.properties           ← errores de DataBinding personalizados
    └── templates/
        ├── layout/
        │   └── base.html             ← navbar, footer y alertas (fragmentos)
        └── productos/
            ├── lista.html            ← listado con búsqueda y filtros
            ├── formulario.html       ← creación y edición (mismo HTML)
            ├── detalle.html          ← detalle + sub-tabla con filtro
            └── reporte.html          ← métricas de agregación
```

---

## Patrones incluidos

| Patrón | Archivo | Descripción |
|--------|---------|-------------|
| `@ModelAttribute` | Controller + formulario.html | Formulario unificado crear/editar |
| `@Valid` + `BindingResult` | Controller | Validación con mensajes de error |
| `RedirectAttributes` | Controller | Mensajes flash una sola vez |
| `@InitBinder` | Controller | Manejo de errores de tipo (BigDecimal, Integer) |
| `messages.properties` | resources/ | Alternativa a InitBinder |
| Query Methods | Repository | Búsqueda por criterio sin SQL |
| `@Query` JPQL | Repository | Consultas complejas y reportes |
| `@Modifying` + `@Transactional` | Repository | Actualización personalizada |
| Fragmentos Thymeleaf | layout/base.html | Navbar y footer reutilizables |
| Filtro por parámetro | Controller + detalle.html | `?filtro=valor` en la URL |

---

## Requisitos

- Java 17+  
- Maven 3.9+  
- MySQL 8.0+  
- IntelliJ IDEA (recomendado)
