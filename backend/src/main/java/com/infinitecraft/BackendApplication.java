package com.infinitecraft;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.neo4j.repository.config.EnableNeo4jRepositories;

// @SpringBootApplication: Anotacion principal que combina 3 cosas:
//   - @Configuration: Esta clase puede definir beans de configuracion.
//   - @EnableAutoConfiguration: Spring configura automaticamente todo segun las dependencias del pom.xml
//     (detecta Neo4j, configura la conexion; detecta Web, levanta Tomcat, etc.).
//   - @ComponentScan: Escanea automaticamente todos los paquetes hijos de "com.infinitecraft"
//     buscando clases con @Controller, @Service, @Repository, etc. para registrarlas.

// @EnableNeo4jRepositories: Le indica a Spring donde buscar las interfaces de repositorio
// de Neo4j (ElementRepository, UserRepository). Sin esta anotacion, Spring no sabria
// que tiene que crear implementaciones automaticas de esas interfaces.
@SpringBootApplication
@EnableNeo4jRepositories(basePackages = "com.infinitecraft.repository")
public class BackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }

}
