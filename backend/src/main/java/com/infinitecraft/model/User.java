package com.infinitecraft.model;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;
import org.springframework.data.neo4j.core.schema.GeneratedValue;

// @Node: Marca esta clase como un nodo de Neo4j con etiqueta "User".
// Cada usuario del juego es un nodo en el grafo. Las relaciones que parten
// de User hacia Element son:
//   - (User)-[:TIENE_DISPONIBLE]->(Element) = elementos que puede usar en combinaciones
//   - (User)-[:DESCUBRIO]->(Element) = elementos que ha descubierto por primera vez
// Estas relaciones NO se definen aqui sino que se crean/consultan con queries Cypher
// en los repositorios y servicios.
@Node
public class User {

    @Id
    @GeneratedValue
    private Long id;

    // Nombre del jugador. Se almacena como propiedad "nombre" en el nodo de Neo4j.
    @Property("nombre")
    private String nombre;

    // Constructor vacio requerido por Spring/Neo4j para instanciar desde la BD.
    public User() {}

    public User(String nombre) {
        this.nombre = nombre;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
