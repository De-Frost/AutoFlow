package com.autoflow.controller;

import com.autoflow.domain.Espacio;
import com.autoflow.service.EspacioService;
import jakarta.validation.Valid;
import java.time.*;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/espacio")
public class EspacioController {
    private final EspacioService servicio;
    private final MessageSource messageSource;
    @GetMapping("/listado")
    public String listado(Model model) {
        model.addAttribute("espacios", servicio.listar()); return "espacio/listado";
    }
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("espacio", new Espacio()); return "espacio/formulario";
    }
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        model.addAttribute("espacio", servicio.obtener(id)); return "espacio/formulario";
    }
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Espacio espacio, BindingResult binding, Model model, RedirectAttributes flash, Locale locale) {
        if (binding.hasErrors()) return "espacio/formulario";
        try { servicio.guardar(espacio); }
        catch (IllegalArgumentException ex) { model.addAttribute("error", messageSource.getMessage(ex.getMessage(), null, locale)); return "espacio/formulario"; }
        catch (DataIntegrityViolationException ex) {
            model.addAttribute("error", messageSource.getMessage("espacio.error03", null, locale)); return "espacio/formulario";
        }
        flash.addFlashAttribute("todoOk", messageSource.getMessage("mensaje.actualizado", null, locale)); return "redirect:/espacio/listado";
    }
    @GetMapping("/{id}/estado")
    public String confirmarEstado(@PathVariable Integer id, Model model) {
        model.addAttribute("espacio", servicio.obtener(id)); return "espacio/estado";
    }
    @PostMapping("/{id}/estado")
    public String estado(@PathVariable Integer id, @RequestParam boolean activo, RedirectAttributes flash, Locale locale) {
        servicio.cambiarEstado(id, activo);
        flash.addFlashAttribute("todoOk", messageSource.getMessage(activo ? "espacio.exitoactivar" : "espacio.exitodesactivar", null, locale));
        return "redirect:/espacio/listado";
    }
    @GetMapping("/disponibilidad")
    public String disponibilidad(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha, Model model) {
        if (fecha == null) fecha = LocalDate.now(ZoneId.of("America/Costa_Rica"));
        model.addAttribute("fecha", fecha); model.addAttribute("franjas", servicio.franjas());
        model.addAttribute("filas", servicio.disponibilidad(fecha)); return "espacio/disponibilidad";
    }
}
