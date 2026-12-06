package com.autoflow.controller;

import com.autoflow.service.UsuarioService;
import jakarta.mail.MessagingException;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
@RequestMapping("/recuperar")
public class RecuperarController {

    private final UsuarioService usuarioService;

    @GetMapping
    public String recuperar() {
        return "recuperar";
    }

    @PostMapping("/enviar")
    public String enviar(@RequestParam("username") String username,
            @RequestParam("correo") String correo, Locale locale) {
        try {
            usuarioService.recuperar(username, correo, locale);
        } catch (MessagingException | MailException e) {
            return "redirect:/recuperar?error"; //No se pudo enviar el correo
        }
        return "redirect:/login?recuperado";
    }
}
