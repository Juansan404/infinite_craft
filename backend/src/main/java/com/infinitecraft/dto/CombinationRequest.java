package com.infinitecraft.dto;

// DTO = Data Transfer Object (Objeto de Transferencia de Datos).
// Esta clase NO se guarda en la base de datos. Su unica funcion es
// transportar datos entre el frontend y el backend.
//
// Cuando el frontend quiere combinar dos elementos, envia un JSON asi:
//   { "userId": 83, "element1Id": 5, "element2Id": 12 }
//
// Spring Boot recibe ese JSON y automaticamente lo convierte en una instancia
// de CombinationRequest usando los setters (deserializacion JSON -> Java).
// Esto ocurre gracias a la anotacion @RequestBody en el controlador.
public class CombinationRequest {

    // ID del usuario que esta haciendo la combinacion.
    // Se necesita para saber a QUIEN asignarle el descubrimiento.
    private Long userId;

    // IDs de los dos elementos que el usuario quiere combinar.
    // Estos IDs corresponden a los nodos Element en Neo4j.
    private Long element1Id;
    private Long element2Id;

    // Constructor vacio: Necesario para que Spring pueda crear la instancia
    // antes de rellenar los campos con los datos del JSON.
    public CombinationRequest() {}

    public CombinationRequest(Long userId, Long element1Id, Long element2Id) {
        this.userId = userId;
        this.element1Id = element1Id;
        this.element2Id = element2Id;
    }

    // Getters y Setters: Spring los usa internamente para mapear
    // cada campo del JSON a su campo Java correspondiente.

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getElement1Id() {
        return element1Id;
    }

    public void setElement1Id(Long element1Id) {
        this.element1Id = element1Id;
    }

    public Long getElement2Id() {
        return element2Id;
    }

    public void setElement2Id(Long element2Id) {
        this.element2Id = element2Id;
    }
}
