package com.infinitecraft.repository;

import com.infinitecraft.model.User;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.stereotype.Repository;

// Repositorio basico para la entidad User.
// No define metodos propios porque solo necesita las operaciones CRUD
// heredadas de Neo4jRepository: findAll(), findById(), save(), deleteById(), etc.
// Las queries mas complejas relacionadas con usuarios (como obtener sus elementos
// o descubrimientos) estan en ElementRepository porque devuelven Element, no User.
@Repository
public interface UserRepository extends Neo4jRepository<User, Long> {
}
