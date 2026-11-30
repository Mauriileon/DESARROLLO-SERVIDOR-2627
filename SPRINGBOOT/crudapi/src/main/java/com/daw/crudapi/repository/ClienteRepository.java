package com.daw.crudapi.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import com.daw.crudapi.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

// Busca un cliente a partir de su email.
Optional<Cliente> findByEmail(String email);

// Recupera los ocho primeros clientes usando el orden indicado.
List<Cliente> findTop8By(Sort sort);

// Comprueba si existe un cliente cuya edad sea igual o menor al valor recibido.
boolean  existsByEdadLessThanEqual(int edad);



}
