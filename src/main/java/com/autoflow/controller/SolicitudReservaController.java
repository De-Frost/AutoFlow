package com.autoflow.controller;

import com.autoflow.domain.Reserva;
import com.autoflow.domain.Vehiculo;
import com.autoflow.service.SolicitudReservaService;
import jakarta.validation.Valid;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

//HU-R07: Solicitar reserva en linea (usuario con rol CLIENTE)
@Controller
@RequiredArgsConstructor
@RequestMapping("/reserva")
public class SolicitudReservaController {

    private final SolicitudReservaService solicitudReservaService;
    private final MessageSource messageSource;

    //Formulario "Realizar reserva al taller"
    @GetMapping("/solicitar")
    public String solicitar(Model model, RedirectAttributes redirectAttributes, Locale locale) {
        var cliente = solicitudReservaService.getCliente(usuarioActual());
        if (cliente.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", messageSource.getMessage("solicitud.error01", null, locale));
            return "redirect:/";
        }
        model.addAttribute("cliente", cliente.get());
        model.addAttribute("vehiculos", solicitudReservaService.getVehiculos(cliente.get()));
        //Si se regresa por un error, el formulario conserva los datos digitados
        if (!model.containsAttribute("reserva")) {
            var reserva = new Reserva();
            reserva.setVehiculo(new Vehiculo());
            model.addAttribute("reserva", reserva);
        }
        return "reserva/solicitar";
    }

    //Boton "Confirmar reserva"
    @PostMapping("/solicitar")
    public String confirmar(@Valid Reserva reserva, BindingResult bindingResult,
            RedirectAttributes redirectAttributes, Locale locale) {
        String mensaje = "reserva.error01";
        if (!bindingResult.hasErrors()) {
            try {
                var nueva = solicitudReservaService.solicitar(reserva, usuarioActual());
                return "redirect:/reserva/confirmada/" + nueva.getIdReserva();
            } catch (IllegalArgumentException e) {
                mensaje = e.getMessage(); //La llave que puso el servicio
            }
        }
        if (reserva.getVehiculo() == null) {
            reserva.setVehiculo(new Vehiculo());
        }
        redirectAttributes.addFlashAttribute("reserva", reserva);
        redirectAttributes.addFlashAttribute("error", messageSource.getMessage(mensaje, null, locale));
        return "redirect:/reserva/solicitar";
    }

    //Pantalla "Reserva confirmada!"
    @GetMapping("/confirmada/{idReserva}")
    public String confirmada(@PathVariable("idReserva") Integer idReserva, Model model,
            RedirectAttributes redirectAttributes, Locale locale) {
        var reserva = solicitudReservaService.getReservaDelCliente(idReserva, usuarioActual());
        if (reserva.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", messageSource.getMessage("solicitud.error04", null, locale));
            return "redirect:/reserva/solicitar";
        }
        model.addAttribute("reserva", reserva.get());
        return "reserva/confirmada";
    }

    //Username del usuario que inicio sesion (igual que en la tienda)
    private String usuarioActual() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
