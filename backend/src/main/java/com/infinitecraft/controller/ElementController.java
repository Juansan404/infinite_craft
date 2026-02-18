package com.infinitecraft.controller;

import com.infinitecraft.model.Element;
import com.infinitecraft.repository.ElementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// @RestController: Combina @Controller + @ResponseBody.
// Indica que esta clase es un controlador REST: recibe peticiones HTTP
// y devuelve datos (JSON) directamente, no vistas HTML.
//
// @RequestMapping("/api/elements"): Todas las rutas de este controlador
// empiezan por "/api/elements". Es el prefijo comun.
//
// @CrossOrigin(origins = "*"): Permite peticiones desde cualquier origen (CORS).
// El frontend corre en localhost:3000 y el backend en localhost:8080,
// son origenes distintos, asi que sin CORS el navegador bloquearia las peticiones.
@RestController
@RequestMapping("/api/elements")
@CrossOrigin(origins = "*")
public class ElementController {

    // Spring inyecta automaticamente el repositorio.
    // Este controlador accede directamente al repositorio porque las operaciones
    // son simples (CRUD basico, sin logica de negocio).
    @Autowired
    private ElementRepository elementRepository;

    // GET /api/elements
    // Devuelve TODOS los elementos de la base de datos como un array JSON.
    // findAll() es un metodo heredado de Neo4jRepository.
    // El frontend NO usa este endpoint (usa getUserElements en su lugar),
    // pero esta disponible para pruebas o administracion.
    @GetMapping
    public List<Element> getAllElements() {
        return elementRepository.findAll();
    }

    // GET /api/elements/{id}  (ej: /api/elements/5)
    // @PathVariable: Extrae el valor {id} de la URL y lo pasa como parametro.
    // findById() devuelve Optional<Element>. orElse(null) devuelve null si no existe.
    @GetMapping("/{id}")
    public Element getElementById(@PathVariable Long id) {
        return elementRepository.findById(id).orElse(null);
    }

    // POST /api/elements
    // @RequestBody: Spring convierte automaticamente el JSON del cuerpo de la
    // peticion en un objeto Element (deserializacion).
    // save() guarda el elemento en Neo4j y devuelve el elemento guardado (con ID asignado).
    @PostMapping
    public Element createElement(@RequestBody Element element) {
        return elementRepository.save(element);
    }
}
