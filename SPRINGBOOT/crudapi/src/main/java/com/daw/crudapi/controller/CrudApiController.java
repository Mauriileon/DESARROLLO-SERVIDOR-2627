package com.daw.crudapi.controller;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import com.daw.crudapi.model.Cliente;
import com.daw.crudapi.model.Direccion;
import com.daw.crudapi.repository.ClienteRepository;
import com.daw.crudapi.repository.DireccionRepository;
import com.daw.crudapi.repository.PedidoRepository;

import net.datafaker.Faker;

// Controlador REST: sus respuestas se envían como datos JSON.
@RestController
// Prefijo común para todas las rutas de este controlador.
@RequestMapping("/crudapi")
public class CrudApiController {

    // Repositorios utilizados para acceder a clientes, direcciones y pedidos.
    @Autowired
    ClienteRepository repoCli;
    @Autowired
    DireccionRepository repoDir;
    @Autowired
    PedidoRepository repoPed;

    // Generador de datos falsos con formato en español.
    private final Faker faker = new Faker(Locale.forLanguageTag("es-ES"));

    // Crea y guarda un cliente de ejemplo con una dirección.
    @GetMapping
    public String index() {
        // Genera los datos personales del nuevo cliente.
        Cliente cliente = new Cliente();
        cliente.setNombre(faker.name().firstName());
        cliente.setApellidos(faker.name().lastName());
        cliente.setEmail(faker.internet().emailAddress());
        cliente.setTelefono(faker.phoneNumber().cellPhone());

        // Crea una dirección aleatoria.
        Direccion direccion = new Direccion(null, faker.address().streetAddress(),
                Integer.toString(faker.number().numberBetween(1, 100)), faker.address().city(),
                faker.address().zipCode(), null);

        cliente.addDireccion(direccion);

        // Guarda el cliente y obtiene la entidad con su identificador generado.
        Cliente clienteGuardado = repoCli.save(cliente);
        // Guarda por separado la dirección creada.
        repoDir.save(direccion);

        // Busca un cliente concreto por su identificador.
        cliente = repoCli.findById(1L).orElse(null);

        // Devuelve el texto generado por la entidad guardada.
        return clienteGuardado.toString();
    }

    // Prueba varias consultas, ordenaciones, paginación y eliminaciones.
    @GetMapping("/testconsultas")
    public String testConsultas() {

        List<Cliente> listaClientes;

        // Define página, tamaño y varios criterios de ordenación.
        Pageable paginacion = PageRequest.of(1,40,Sort.by(Sort.Order.asc("nombre"),Sort.Order.desc("email")));

        // Recupera una página con los clientes y los datos de paginación.
        Page<Cliente> pagina = repoCli.findAll(paginacion);

        // Obtiene todos los clientes ordenados por nombre de forma descendente.
        listaClientes = repoCli.findAll(Sort.by("nombre").descending());

        // Elimina el cliente cuyo identificador sea 3 si existe.
        if (repoCli.existsById(3L))
            repoCli.deleteById(3L);

        // Extrae de la página la lista de entidades contenidas.
        listaClientes = pagina.getContent();

        // Busca un cliente concreto por su email.
        Optional<Cliente> cliente = repoCli.findByEmail("cliente.d8e4d76b@villalpando.org");

        // Recupera los primeros ocho clientes ordenados por edad ascendente.
        listaClientes = repoCli.findTop8By(Sort.by("edad").ascending());

        // Comprueba si existe algún cliente menor o igual a cinco años.
        boolean existenMenores = repoCli.existsByEdadLessThanEqual(5);

        return existenMenores?"Existen Menores":"No existen menores";

    }

    

}
