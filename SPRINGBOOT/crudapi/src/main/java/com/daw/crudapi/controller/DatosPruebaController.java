package com.daw.crudapi.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.daw.crudapi.service.DatosPruebaService;
import com.daw.crudapi.service.DatosPruebaService.ResumenGeneracion;

import lombok.RequiredArgsConstructor;

// Controlador REST que expone operaciones para generar datos de prueba.
@RestController
@RequestMapping("/datos")
@RequiredArgsConstructor
public class DatosPruebaController {

    // Servicio encargado de crear los registros ficticios.
    private final DatosPruebaService datosPruebaService;

    // Genera clientes y devuelve cuántos registros relacionados creó.
    // GET http://localhost:8080/datos/clientes?cantidad=10
    @GetMapping("/clientes")
    public ResumenGeneracion generarClientes(@RequestParam(defaultValue = "5") int cantidad) {
        return datosPruebaService.generarClientes(cantidad);
    }

    // Genera pedidos para clientes existentes y devuelve el resumen.
    // GET http://localhost:8080/datos/pedidos?cantidad=20
    @GetMapping("/pedidos")
    public ResumenGeneracion generarPedidos(@RequestParam(defaultValue = "10") int cantidad) {
        return datosPruebaService.generarPedidos(cantidad);
    }
}