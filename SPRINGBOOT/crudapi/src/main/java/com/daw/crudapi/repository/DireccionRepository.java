package com.daw.crudapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.daw.crudapi.model.Direccion;

// Repositorio JPA que proporciona las operaciones CRUD básicas para direcciones.
public interface DireccionRepository extends JpaRepository<Direccion, Long> {

}
