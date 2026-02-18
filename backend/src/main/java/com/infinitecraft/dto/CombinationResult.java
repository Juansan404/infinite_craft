package com.infinitecraft.dto;

import com.infinitecraft.model.Element;

// DTO de RESPUESTA: Cuando el backend procesa una combinacion, devuelve
// esta clase como JSON al frontend. Ejemplo de respuesta:
//   { "resultado": {"id":15, "nombre":"Vapor", "emoji":"♨", "esBasico":false},
//     "esNuevo": true,
//     "mensaje": "¡Nuevo descubrimiento!" }
//
// Spring Boot convierte automaticamente esta clase a JSON (serializacion Java -> JSON)
// cuando el controlador la devuelve como respuesta HTTP.
public class CombinationResult {

    // El elemento resultante de la combinacion.
    // Sera null si la combinacion no produce nada (no existe esa receta en la BD).
    private Element resultado;

    // true si es la primera vez que este usuario descubre el elemento.
    // false si ya lo habia descubierto antes.
    // El frontend usa este campo para decidir si muestra la animacion especial
    // de "nuevo descubrimiento" y si recarga la lista de elementos.
    private Boolean esNuevo;

    // Mensaje descriptivo para mostrar al usuario.
    // Puede ser: "¡Nuevo descubrimiento!", "Ya conocías este elemento",
    // o "Esta combinación no produce nada".
    private String mensaje;

    public CombinationResult() {}

    public CombinationResult(Element resultado, Boolean esNuevo, String mensaje) {
        this.resultado = resultado;
        this.esNuevo = esNuevo;
        this.mensaje = mensaje;
    }

    public Element getResultado() {
        return resultado;
    }

    public void setResultado(Element resultado) {
        this.resultado = resultado;
    }

    public Boolean getEsNuevo() {
        return esNuevo;
    }

    public void setEsNuevo(Boolean esNuevo) {
        this.esNuevo = esNuevo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
