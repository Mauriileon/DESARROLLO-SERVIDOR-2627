package com.daw.crudapi.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.daw.crudapi.model.Cliente;
import com.daw.crudapi.repository.ClienteRepository;
import org.springframework.web.bind.annotation.PutMapping;

@Controller
@RequestMapping("/cliente")
public class MainController {

    // Repositorio que permite consultar y modificar los clientes en la base de datos.
    @Autowired
    ClienteRepository repoCli;

    // Muestra una página de clientes (10 por página) y la entrega a la vista HTML.
    @GetMapping("lista")
    public String listaClientes(@RequestParam(defaultValue = "0") int pagina, Model model) {

        // Calcula qué bloque de 10 clientes debe recuperar según el número de página.
        Pageable pageable = PageRequest.of(pagina, 10);
        // Obtiene los clientes paginados desde la base de datos.
        Page<Cliente> clientes = repoCli.findAll(pageable);

        // Añade los datos al modelo para que la plantilla Thymeleaf pueda mostrarlos.
        model.addAttribute("clientes", clientes);

        return "listaClientes";
    }


    // Elimina primero los pedidos relacionados y después borra el cliente indicado por {id}.
    @DeleteMapping("/{id}/eliminar")
    public String eliminarCliente(@PathVariable long id) {

        // Busca el cliente; si no existe, interrumpe la operación.
        Cliente cliente = repoCli.findById(id).orElseThrow();

        // Vacía la colección de pedidos para marcarlos como huérfanos y eliminarlos.
        cliente.getPedidos().clear();
        // Fuerza ahora la ejecución de los DELETE de los pedidos pendientes.
        repoCli.flush();

        // Elimina el registro del cliente por su identificador.
        repoCli.deleteById(id);

        // Redirige a la lista para mostrar el resultado de la eliminación.
        return "redirect:/cliente/lista";
    }

    // Carga un cliente existente y muestra sus datos en el formulario de edición.
    @GetMapping("/editar/{id}")
    public String editarCliente(@PathVariable long id,Model model, RedirectAttributes ra)
    {

        // Busca el cliente asociado al identificador recibido en la URL.
        Optional<Cliente> opCli = repoCli.findById(id);

        // Si no existe, conserva un mensaje temporal y vuelve a la lista.
        if (!opCli.isPresent()) 
        {
            ra.addFlashAttribute("errror", "El cliente con id " + id + " no existe");
            return "redirect:/cliente/lista";
        }

        // Entrega la entidad cargada al formulario para rellenar sus campos.
        model.addAttribute("cliente",opCli.get());

        return "FormularioCliente";
    }

    // Actualiza los datos editables de un cliente manteniendo sus direcciones y pedidos.
    @PutMapping("/{id}/actualizar")
    public String actualizarCliente(@PathVariable String id, Model model,@ModelAttribute Cliente cliente,RedirectAttributes ra) {

        // Recupera el cliente guardado para conservar las relaciones que no aparecen en el formulario.
        Optional<Cliente> antiguo = repoCli.findById(cliente.getId());

        // Comprueba que el cliente exista antes de intentar modificarlo.
        if (repoCli.findById(cliente.getId()).isEmpty())
        {
            model.addAttribute("error", "El cliente no existe");
            return "FormularioCliente";
        }

        // Conserva las direcciones y pedidos asociados al cliente antiguo.
        cliente.setDirecciones(antiguo.get().getDirecciones());
        cliente.setPedidos(antiguo.get().getPedidos());

        // Guarda el cliente con los datos recibidos del formulario.
        repoCli.save(cliente);

        // Envía un mensaje temporal al hacer la redirección y vuelve a la lista.
        ra.addFlashAttribute("sucess","Cliente modificado correctamente");
        return "redirect:/cliente/lista";
    }

    // Prepara un cliente vacío para crear un registro nuevo desde el formulario.
    @GetMapping("/nuevo")
    public String formularioNuevo(Model model)
    {
        // Crea una entidad nueva para que el formulario la rellene.
        Cliente nuevo = new Cliente();
        // Establece una edad inicial para el campo del formulario.
        nuevo.setEdad(18);
        // Entrega la entidad nueva a la vista a través del modelo.
        model.addAttribute("cliente",nuevo);

        return "FormularioCliente";
    }

    // Recibe los datos del formulario y crea un nuevo cliente.
    @PostMapping("/insertar")
    public String insertarCliente(@ModelAttribute Cliente cliente, Model model, RedirectAttributes ra)
    {

        // Comprueba que el email no esté registrado en otro cliente.
        if (repoCli.findByEmail(cliente.getEmail()).isPresent())
        {
            model.addAttribute("error", "Ya existe un cliente con ese email");
            return "FormularioCliente";
        }

        // Guarda el nuevo cliente en la base de datos.
        repoCli.save(cliente);

        // Conserva el mensaje de éxito durante la redirección a la lista.
        ra.addFlashAttribute("sucess", "El cliente " + cliente.getNombre() + " ha sido insertado correctamente");
        return "redirect:/cliente/lista";

    }


}
