package com.autoflow.controller;

import com.autoflow.domain.Vehiculo;
import com.autoflow.service.ClienteService;
import com.autoflow.service.VehiculoService;
import jakarta.validation.Valid;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

//HU-R13: Registrar vehiculo (Menu Vehiculos > Registro)
@Controller
@RequiredArgsConstructor
@RequestMapping("/vehiculo")
public class VehiculoController {

    private final VehiculoService vehiculoService;
    private final ClienteService clienteService;
    private final MessageSource messageSource;

    //Vehiculos registrados con busqueda
    @GetMapping("/listado")
    public String listado(@RequestParam(value = "buscar", required = false) String buscar, Model model) {
        //El cliente solo ve sus vehiculos; el personal ve todos
        var vehiculos = esCliente()
                ? vehiculoService.buscarDelCliente(usuarioActual().getName(), buscar)
                : vehiculoService.buscar(buscar);
        model.addAttribute("vehiculos", vehiculos);
        model.addAttribute("totalVehiculos", vehiculos.size());
        model.addAttribute("buscar", buscar);
        return "vehiculo/listado";
    }

    //Paso 1: buscar al cliente propietario por nombre o identificacion
    @GetMapping("/propietario")
    public String propietario(@RequestParam(value = "buscar", required = false) String buscar, Model model) {
        if (esCliente()) {
            return "redirect:/acceso_denegado"; //Solo el personal registra vehiculos
        }
        model.addAttribute("clientes", clienteService.buscar(buscar));
        model.addAttribute("buscar", buscar);
        return "vehiculo/propietario";
    }

    //Paso 2: formulario con los datos del propietario seleccionado
    @GetMapping("/agregar/{idCliente}")
    public String agregar(@PathVariable("idCliente") Integer idCliente, Model model,
            RedirectAttributes redirectAttributes, Locale locale) {
        if (esCliente()) {
            return "redirect:/acceso_denegado";
        }
        var cliente = clienteService.getCliente(idCliente);
        if (cliente.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", messageSource.getMessage("vehiculo.error01", null, locale));
            return "redirect:/vehiculo/propietario";
        }
        model.addAttribute("cliente", cliente.get());
        model.addAttribute("vehiculosCliente", vehiculoService.getVehiculosCliente(idCliente));
        //Si se regresa por un error, el formulario conserva los datos digitados
        if (!model.containsAttribute("vehiculo")) {
            model.addAttribute("vehiculo", new Vehiculo());
        }
        return "vehiculo/agregar";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Vehiculo vehiculo, BindingResult bindingResult,
            @RequestParam("idCliente") Integer idCliente,
            RedirectAttributes redirectAttributes, Locale locale) {
        if (esCliente()) {
            return "redirect:/acceso_denegado";
        }
        String mensaje = "vehiculo.error04";
        if (!bindingResult.hasErrors()) {
            try {
                vehiculoService.registrar(vehiculo, idCliente);
                redirectAttributes.addFlashAttribute("todoOk", messageSource.getMessage("vehiculo.exito", null, locale));
                return "redirect:/vehiculo/listado";
            } catch (DataIntegrityViolationException e) {
                mensaje = "vehiculo.error02"; //La placa ya existe
            } catch (IllegalArgumentException e) {
                mensaje = e.getMessage(); //La llave que puso el servicio
            }
        }
        if ("vehiculo.error01".equals(mensaje)) {
            redirectAttributes.addFlashAttribute("error", messageSource.getMessage(mensaje, null, locale));
            return "redirect:/vehiculo/propietario";
        }
        redirectAttributes.addFlashAttribute("vehiculo", vehiculo);
        redirectAttributes.addFlashAttribute("error", messageSource.getMessage(mensaje, null, locale));
        return "redirect:/vehiculo/agregar/" + idCliente;
    }

    //Usuario que inicio sesion (igual que en la tienda)
    private Authentication usuarioActual() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    //El rol se guarda como ROLE_CLIENTE (ver UsuarioDetailsService)
    private boolean esCliente() {
        return usuarioActual().getAuthorities().stream()
                .anyMatch(a -> "ROLE_CLIENTE".equals(a.getAuthority()));
    }
}
