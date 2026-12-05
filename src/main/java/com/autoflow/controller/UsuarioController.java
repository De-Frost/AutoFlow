package com.autoflow.controller;

import com.autoflow.domain.Usuario;
import com.autoflow.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(@RequestParam(value = "buscar", required = false) String buscar, Model model) {
        var usuarios = usuarioService.buscar(buscar);
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalUsuarios", usuarios.size());
        model.addAttribute("buscar", buscar);
        model.addAttribute("roles", usuarioService.getRoles());
        model.addAttribute("clientes", usuarioService.getClientesSinCuenta());
        model.addAttribute("usuario", new Usuario()); //Objeto vacio para el modal de registrar
        return "usuario/listado";
    }

    @GetMapping("/modificar/{idUsuario}")
    public String modificar(@PathVariable("idUsuario") Integer idUsuario, Model model,
            RedirectAttributes redirectAttributes, Locale locale) {
        var buscado = usuarioService.getUsuario(idUsuario);
        if (buscado.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", messageSource.getMessage("usuario.error01", null, locale));
            return "redirect:/usuario/listado";
        }
        var usuario = buscado.get();
        model.addAttribute("esCliente", "CLIENTE".equals(usuario.getRol().getNombre()));
        model.addAttribute("roles", usuarioService.getRolesDePersonal());
        model.addAttribute("cliente", usuarioService.getClienteDe(idUsuario).orElse(null));
        usuario.setPassword(""); //Al final: la contrasena cifrada no se muestra en el formulario
        model.addAttribute("usuario", usuario);
        return "usuario/modifica";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Usuario usuario, BindingResult bindingResult,
            @RequestParam(value = "idRol", required = false) Integer idRol,
            @RequestParam(value = "idCliente", required = false) Integer idCliente,
            RedirectAttributes redirectAttributes, Locale locale) {
        String titulo = "todoOk";
        String mensaje = "mensaje.actualizado";
        if (bindingResult.hasErrors()) {
            titulo = "error";
            mensaje = "usuario.error07";
        } else {
            try {
                usuarioService.save(usuario, idRol, idCliente);
            } catch (IllegalArgumentException e) {
                titulo = "error"; //La clave del mensaje viene en la excepcion
                mensaje = e.getMessage();
            } catch (DataIntegrityViolationException e) {
                titulo = "error"; //El nombre de usuario ya existe
                mensaje = "usuario.error02";
            }
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, locale));
        return "redirect:/usuario/listado";
    }
}
