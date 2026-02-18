package com.infinitecraft.repository;

import com.infinitecraft.model.Element;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// @Repository: Marca esta interfaz como un componente de acceso a datos.
// Spring la detecta automaticamente y crea una implementacion en tiempo de ejecucion.
//
// Neo4jRepository<Element, Long>: Interfaz base que proporciona operaciones CRUD
// Spring Data Neo4j genera automaticamente el codigo que ejecuta las queries contra Neo4j.
@Repository
public interface ElementRepository extends Neo4jRepository<Element, Long> {

    // Metodo derivado (Query Method): Spring genera automaticamente la query Cypher
    // a partir del nombre del metodo. "findByNombre" se traduce a:
    //   MATCH (e:Element) WHERE e.nombre = $nombre RETURN e
    // Devuelve Optional porque puede no existir un elemento con ese nombre.
    Optional<Element> findByNombre(String nombre);

    // @Query: Permite escribir queries Cypher personalizadas cuando la generacion
    // automatica no es suficiente.
    //
    // Esta query recorre el grafo: parte del nodo User, sigue la relacion
    // TIENE_DISPONIBLE, y llega a los nodos Element conectados.
    // $userId es un parametro que Spring inyecta automaticamente desde el argumento del metodo.
    // Ordena los resultados: primero los basicos (DESC = true primero), luego por nombre.
    @Query("MATCH (u:User)-[:TIENE_DISPONIBLE]->(e:Element) " +
            "WHERE id(u) = $userId " +
            "RETURN e ORDER BY e.es_basico DESC, e.nombre")
    List<Element> getUserElements(Long userId);

    // Devuelve los elementos que el usuario ha DESCUBIERTO (primera vez que los obtuvo).
    // Sigue la relacion DESCUBRIO desde User hasta Element.
    // Se usa en el frontend para mostrar el modal de "Tus Descubrimientos".
    @Query("MATCH (u:User)-[:DESCUBRIO]->(e:Element) " +
            "WHERE id(u) = $userId " +
            "RETURN e ORDER BY e.nombre")
    List<Element> getDiscoveredElements(Long userId);

    // QUERY MAS IMPORTANTE DEL PROYECTO: Busca si dos elementos se pueden combinar.
    //
    // En el grafo, las combinaciones se almacenan asi:
    //   (Agua)-[:COMBINA_CON {resultado: id_de_Vapor}]->(Fuego)
    //
    // La query hace:
    //   1. Busca una relacion COMBINA_CON entre element1 y element2
    //   2. La relacion tiene una propiedad "resultado" con el ID del elemento resultante
    //   3. Busca ese elemento resultado por su ID
    //   4. Lo devuelve (o vacio si no existe la combinacion)
    //
    // Devuelve Optional<Element>: presente si la combinacion existe, vacio si no.
    @Query("MATCH (e1:Element)-[c:COMBINA_CON]->(e2:Element) " +
            "WHERE id(e1) = $element1Id AND id(e2) = $element2Id " +
            "MATCH (resultado:Element) WHERE id(resultado) = c.resultado " +
            "RETURN resultado")
    Optional<Element> combineElements(Long element1Id, Long element2Id);

    // Comprueba si un usuario ya descubrio un elemento concreto.
    // count(e) > 0 devuelve true si existe al menos una relacion DESCUBRIO
    // entre ese usuario y ese elemento.
    // Se usa en GameService para saber si hay que crear la relacion DESCUBRIO
    // o si el usuario ya la tenia.
    @Query("MATCH (u:User)-[:DESCUBRIO]->(e:Element) " +
            "WHERE id(u) = $userId AND id(e) = $elementId " +
            "RETURN count(e) > 0")
    Boolean hasDiscovered(Long userId, Long elementId);
}
