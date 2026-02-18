package com.infinitecraft.service;

import com.infinitecraft.dto.CombinationResult;
import com.infinitecraft.model.Element;
import com.infinitecraft.repository.ElementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

import java.util.Optional;

// @Service: Marca esta clase como un servicio de la capa de negocio.
// Los servicios contienen la LOGICA del juego (las reglas), separada de
// los controladores (que solo reciben/envian HTTP) y los repositorios
// (que solo acceden a la BD). Esta separacion en capas es un patron
// estandar de Spring: Controller -> Service -> Repository.
@Service
public class GameService {

    // @Autowired: Spring inyecta automaticamente una instancia del repositorio.
    // No necesitamos hacer "new ElementRepository()" porque Spring lo gestiona.
    // Esto se llama "inyeccion de dependencias".
    @Autowired
    private ElementRepository elementRepository;

    // Neo4jClient: Cliente de bajo nivel para ejecutar queries Cypher directamente.
    // Se usa cuando necesitamos queries que no encajan en el repositorio
    // (como crear relaciones dinamicamente con parametros).
    @Autowired
    private Neo4jClient neo4jClient;

    // METODO PRINCIPAL: Logica completa de una combinacion.
    // Recibe: ID del usuario, IDs de los 2 elementos a combinar.
    // Devuelve: Un CombinationResult con el elemento resultante (o null).
    public CombinationResult combineElements(Long userId, Long element1Id, Long element2Id) {

        // PASO 1: Buscar en la BD si existe una combinacion entre estos dos elementos.
        // combineElements() busca la relacion (Element1)-[:COMBINA_CON]->(Element2)
        // y devuelve el elemento resultado. Devuelve Optional (puede estar vacio).
        Optional<Element> resultadoOpt = elementRepository.combineElements(element1Id, element2Id);

        // PASO 2: Si no existe la combinacion, devolvemos un resultado vacio.
        // El frontend recibira resultado=null y mostrara "Esta combinacion no produce nada".
        if (resultadoOpt.isEmpty()) {
            return new CombinationResult(null, false, "Esta combinación no produce nada");
        }

        // PASO 3: La combinacion existe. Extraemos el elemento resultado.
        Element resultado = resultadoOpt.get();

        // PASO 4: Comprobar si el usuario YA habia descubierto este elemento antes.
        // Esto determina si es un "nuevo descubrimiento" o si ya lo conocia.
        Boolean yaDescubierto = elementRepository.hasDiscovered(userId, resultado.getId());

        // PASO 5: Si el usuario NO lo habia descubierto aun...
        if (!yaDescubierto) {

            // 5a. Crear la relacion DESCUBRIO entre el User y el Element en el grafo.
            // Esta query Cypher: busca el nodo User y el nodo Element por sus IDs,
            // y crea una relacion [:DESCUBRIO] con la fecha/hora actual.
            // datetime() es una funcion de Neo4j que devuelve la fecha y hora actuales.
            neo4jClient.query(
                            "MATCH (u:User), (e:Element) " +
                                    "WHERE id(u) = $userId AND id(e) = $elementId " +
                                    "CREATE (u)-[:DESCUBRIO {fecha: datetime()}]->(e)"
                    )
                    .bind(userId).to("userId")           // .bind() vincula el parametro Java al $userId de la query
                    .bind(resultado.getId()).to("elementId") // vincula el ID del resultado al $elementId de la query
                    .run();                                  // .run() ejecuta la query

            // 5b. Crear (o asegurar que existe) la relacion TIENE_DISPONIBLE.
            // MERGE en vez de CREATE: MERGE crea la relacion SOLO si no existe ya.
            // Esto evita duplicados si se llama varias veces.
            // TIENE_DISPONIBLE significa que el usuario puede usar este elemento
            // en futuras combinaciones (aparece en su sidebar).
            neo4jClient.query(
                            "MATCH (u:User), (e:Element) " +
                                    "WHERE id(u) = $userId AND id(e) = $elementId " +
                                    "MERGE (u)-[:TIENE_DISPONIBLE]->(e)"
                    )
                    .bind(userId).to("userId")
                    .bind(resultado.getId()).to("elementId")
                    .run();

            // Devolvemos el resultado indicando que ES NUEVO.
            // El frontend mostrara la animacion especial de nuevo descubrimiento.
            return new CombinationResult(resultado, true, "¡Nuevo descubrimiento!");

        } else {
            // PASO 6: El usuario ya conocia este elemento.
            // Devolvemos esNuevo=false para que el frontend no recargue la lista.
            return new CombinationResult(resultado, false, "Ya conocías este elemento");
        }
    }
}
