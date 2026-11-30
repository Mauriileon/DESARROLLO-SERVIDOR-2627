package com.daw.crudapi.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.daw.crudapi.model.Cliente;
import com.daw.crudapi.model.Direccion;
import com.daw.crudapi.model.EstadoPedido;
import com.daw.crudapi.model.Pedido;
import com.daw.crudapi.repository.ClienteRepository;
import com.daw.crudapi.repository.DireccionRepository;
import com.daw.crudapi.repository.PedidoRepository;

import lombok.RequiredArgsConstructor;
import net.datafaker.Faker;

@Service
// Genera el constructor que recibe todos los repositorios como dependencias.
@RequiredArgsConstructor
public class DatosPruebaService {

    // Resume las cantidades generadas y permite devolverlas como JSON.
    public record ResumenGeneracion(int clientes, int direcciones, int pedidos) {
    }

    // Dependencias utilizadas para guardar los datos creados.
    private final ClienteRepository clienteRepository;
    private final DireccionRepository direccionRepository;
    private final PedidoRepository pedidoRepository;

    // Generador de datos aleatorios adaptado al español.
    private final Faker faker = new Faker(Locale.forLanguageTag("es-ES"));

    /**
     * Crea clientes nuevos, cada uno con 1-3 direcciones y 0-5 pedidos
     */
    @Transactional
    public ResumenGeneracion generarClientes(int cantidad) {
        // Acumula los totales de direcciones y pedidos creados.
        int totalDirecciones = 0;
        int totalPedidos = 0;

        for (int i = 0; i < cantidad; i++) {
            // Crea un cliente con datos aleatorios.
            Cliente cliente = crearCliente();

            // Decide cuántas direcciones tendrá el cliente.
            int numDirecciones = faker.number().numberBetween(1, 4);
            for (int d = 0; d < numDirecciones; d++) {
                crearDireccion(cliente);
            }

            // Decide cuántos pedidos tendrá el cliente.
            int numPedidos = faker.number().numberBetween(0, 6);
            for (int p = 0; p < numPedidos; p++) {
                crearPedido(cliente);
            }

            totalDirecciones += numDirecciones;
            totalPedidos += numPedidos;
        }
        // Devuelve el resumen con los registros generados.
        return new ResumenGeneracion(cantidad, totalDirecciones, totalPedidos);
    }

    /**
     * Añade pedidos nuevos a clientes que ya existen, elegidos al azar
     */
    @Transactional
    public ResumenGeneracion generarPedidos(int cantidad) {
        // Recupera los clientes disponibles para asignarles pedidos.
        List<Cliente> clientes = clienteRepository.findAll();
        // Si no hay clientes, no se puede crear ningún pedido.
        if (clientes.isEmpty()) {
            return new ResumenGeneracion(0, 0, 0);
        }

        for (int i = 0; i < cantidad; i++) {
            // Selecciona aleatoriamente el cliente destinatario.
            Cliente cliente = clientes.get(faker.number().numberBetween(0, clientes.size()));
            crearPedido(cliente);
        }
        // Devuelve un resumen indicando únicamente los pedidos creados.
        return new ResumenGeneracion(0, 0, cantidad);
    }

    // Construye y guarda un cliente nuevo con datos ficticios únicos.
    private Cliente crearCliente() {
        Cliente cliente = new Cliente();
        cliente.setNombre(faker.name().firstName());
        cliente.setApellidos(faker.name().lastName() + " " + faker.name().lastName());
        cliente.setEdad(faker.number().numberBetween(18, 75));
        // Usa un fragmento único para evitar emails repetidos.
        String sufijo = UUID.randomUUID().toString().substring(0, 8);
        cliente.setEmail("cliente." + sufijo + "@" + faker.internet().domainName());
        cliente.setTelefono(faker.phoneNumber().cellPhone());
        return clienteRepository.save(cliente);
    }

    // Construye una dirección, la enlaza al cliente y la guarda.
    private Direccion crearDireccion(Cliente cliente) {
        Direccion direccion = new Direccion();
        direccion.setCalle(faker.address().streetName());
        direccion.setNumero(faker.address().buildingNumber());
        direccion.setCiudad(faker.address().city());
        direccion.setCodigoPostal(faker.address().zipCode());
        cliente.addDireccion(direccion);
        return direccionRepository.save(direccion);
    }

    // Crea un pedido y lo asigna a una dirección del cliente.
    private void crearPedido(Cliente cliente) {
        // Añade una dirección si el cliente todavía no tiene ninguna.
        if (cliente.getDirecciones().isEmpty()) {
            crearDireccion(cliente);
        }
        List<Direccion> direcciones = cliente.getDirecciones();
        Direccion direccion = direcciones.get(faker.number().numberBetween(0, direcciones.size()));

        Pedido pedido = new Pedido();
        // Asigna una fecha aleatoria dentro del último año.
        pedido.setFechaPedido(LocalDateTime.now()
                .minusDays(faker.number().numberBetween(0, 365))
                .minusMinutes(faker.number().numberBetween(0, 1440)));
        pedido.setEstado(faker.options().option(EstadoPedido.class));
        pedido.setDireccion(direccion);
        cliente.addPedido(pedido);
        pedidoRepository.save(pedido);
    }
}
