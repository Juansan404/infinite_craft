package com.infinitecraft.model;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;
import org.springframework.data.neo4j.core.schema.GeneratedValue;

// @Node: Marca esta clase como un NODO de Neo4j.
// En la base de datos, cada instancia de Element se almacena como un nodo
// con la etiqueta "Element". Esto es equivalente a una tabla en SQL,
// pero en Neo4j los datos se representan como nodos y relaciones (grafo).
@Node
public class Element {

    // @Id: Indica que este campo es el identificador unico del nodo.
    // @GeneratedValue: Neo4j genera automaticamente un ID numerico para cada nodo.
    // Este ID es interno de Neo4j y se usa para referenciar nodos en las queries.
    @Id
    @GeneratedValue
    private Long id;

    // @Property("nombre"): Mapea este campo Java a una propiedad llamada "nombre"
    // dentro del nodo de Neo4j. En la BD, el nodo tendra una propiedad "nombre"
    // con valor "Agua", "Fuego", etc.
    @Property("nombre")
    private String nombre;

    // Emoji representativo del elemento. Se muestra en el frontend como icono visual.
    // Ej: "💧" para Agua, "🔥" para Fuego.
    @Property("emoji")
    private String emoji;

    // Indica si el elemento es uno de los 4 basicos iniciales (Agua, Fuego, Tierra, Aire).
    // Los elementos basicos siempre estan disponibles y no se pueden perder al resetear.
    // Los elementos NO basicos son los que el usuario descubre combinando.
    @Property("es_basico")
    private Boolean esBasico;

    // Constructor vacio: Obligatorio para que Spring/Neo4j pueda crear instancias
    // automaticamente cuando lee datos de la base de datos.
    public Element() {}

    // Constructor con parametros: Se usa para crear elementos nuevos desde codigo.
    public Element(String nombre, String emoji, Boolean esBasico) {
        this.nombre = nombre;
        this.emoji = emoji;
        this.esBasico = esBasico;
    }

    // Getters y Setters: Permiten acceder y modificar los campos.
    // Spring los necesita para serializar/deserializar objetos a JSON
    // (cuando el frontend envia o recibe datos por la API).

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

    public String getEmoji() {
        return emoji;
    }

    public void setEmoji(String emoji) {
        this.emoji = emoji;
    }

    public Boolean getEsBasico() {
        return esBasico;
    }

    public void setEsBasico(Boolean esBasico) {
        this.esBasico = esBasico;
    }
}
