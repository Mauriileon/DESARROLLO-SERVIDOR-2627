package com.daw.crudapi.model;

// Objeto de transferencia que expone solo los datos básicos de un cliente.
public record ClienteDTO(    Long id,
    String nombre,
    String apellidos,
    String email) {



} 
