package com.infinitecraft.controller;

import com.infinitecraft.dto.CombinationRequest;
import com.infinitecraft.dto.CombinationResult;
import com.infinitecraft.model.Element;
import com.infinitecraft.repository.ElementRepository;
import com.infinitecraft.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Controlador principal del JUEGO. Gestiona las rutas bajo "/api/game".
// A diferencia de ElementController (que es CRUD generico), este controlador
// implementa las funcionalidades especificas del juego:
// - Obtener elementos de un usuario
// - Combinar elementos
// - Resetear progreso
@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "*")
public class GameController {

    @Autowired
    private ElementRepository elementRepository;

    // GameService contiene la logica de negocio de las combinaciones.
    // El controlador delega en el servicio, no tiene logica propia de combinacion.
    @Autowired
    private GameService gameService;

    // Neo4jClient se usa directamente aqui para el endpoint de reset,
    // que necesita queries Cypher especificas para borrar relaciones.
    @Autowired
    private Neo4jClient neo4jClient;

    // GET /api/game/users/{userId}/elements
    // Devuelve la lista de elementos DISPONIBLES para un usuario.
    // Estos son los elementos que aparecen en la sidebar del frontend.
    // Incluye los 4 basicos + todos los que ha ido descubriendo.
    // El frontend llama a este endpoint al cargar la pagina (loadUserElements).
    @GetMapping("/users/{userId}/elements")
    public List<Element> getUserElements(@PathVariable Long userId) {
        return elementRepository.getUserElements(userId);
    }

    // GET /api/game/users/{userId}/discovered
    // Devuelve los elementos que el usuario ha DESCUBIERTO.
    // Se usa para el contador "X descubiertos" y para el modal de descubrimientos.
    @GetMapping("/users/{userId}/discovered")
    public List<Element> getDiscoveredElements(@PathVariable Long userId) {
        return elementRepository.getDiscoveredElements(userId);
    }

    // POST /api/game/combine
    // Endpoint principal del juego. Recibe un JSON con userId, element1Id, element2Id.
    // @RequestBody convierte el JSON a CombinationRequest automaticamente.
    // Delega TODA la logica al GameService.combineElements() que:
    //   1. Busca si existe la combinacion
    //   2. Comprueba si el usuario ya la descubrio
    //   3. Crea las relaciones necesarias en Neo4j
    //   4. Devuelve un CombinationResult que Spring convierte a JSON.
    @PostMapping("/combine")
    public CombinationResult combineElements(@RequestBody CombinationRequest request) {
        return gameService.combineElements(
                request.getUserId(),
                request.getElement1Id(),
                request.getElement2Id()
        );
    }

    // POST /api/game/users/{userId}/reset
    // Resetea el progreso de un usuario: borra todas las relaciones con elementos
    // no basicos, dejando solo los 4 elementos iniciales (Agua, Fuego, Tierra, Aire).
    // Se ejecuta cuando el usuario pulsa el boton "RESET" en el frontend.
    @PostMapping("/users/{userId}/reset")
    public String resetUserProgress(@PathVariable Long userId) {

        // QUERY 1: Borrar todas las relaciones DESCUBRIO hacia elementos NO basicos.
        // MATCH encuentra la relacion, WHERE filtra por usuario y por es_basico=false,
        // DELETE r elimina SOLO la relacion (no el nodo Element, que sigue existiendo
        // para otros usuarios).
        neo4jClient.query(
                        "MATCH (u:User)-[r:DESCUBRIO]->(e:Element) " +
                                "WHERE id(u) = $userId AND e.es_basico = false " +
                                "DELETE r"
                )
                .bind(userId).to("userId")  // Vincula el parametro $userId de la query
                .run();                      // Ejecuta la query

        // QUERY 2: Borrar todas las relaciones TIENE_DISPONIBLE hacia elementos NO basicos.
        // Misma logica: el usuario deja de tener disponibles los elementos descubiertos.
        // Los elementos basicos (es_basico=true) NO se tocan, siguen disponibles.
        neo4jClient.query(
                        "MATCH (u:User)-[r:TIENE_DISPONIBLE]->(e:Element) " +
                                "WHERE id(u) = $userId AND e.es_basico = false " +
                                "DELETE r"
                )
                .bind(userId).to("userId")
                .run();

        // Devuelve un String simple como confirmacion.
        // Spring lo envia como texto plano (no JSON) porque es un String, no un objeto.
        return "Progreso reseteado correctamente";
    }
}
