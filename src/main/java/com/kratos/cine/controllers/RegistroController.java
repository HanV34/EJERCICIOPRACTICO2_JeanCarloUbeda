package com.kratos.cine.controllers;

import com.kratos.cine.forms.RegistroForm;
import com.kratos.cine.service.ReglaNegocioException;
import com.kratos.cine.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistroController {

    private final UsuarioService usuarioService;

    public RegistroController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/registro")
    public String formulario(Authentication autenticacion, Model model) {
        if (InicioController.estaAutenticado(autenticacion)) {
            return "redirect:/cartelera";
        }
        model.addAttribute("registroForm", new RegistroForm());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("registroForm") RegistroForm form,
                            BindingResult resultado,
                            RedirectAttributes redirect) {
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmarPassword())) {
            resultado.rejectValue("confirmarPassword", "diferente", "Las contraseñas no coinciden.");
        }
        if (resultado.hasErrors()) {
            return "registro";
        }
        try {
            usuarioService.registrar(form);
        } catch (ReglaNegocioException ex) {
            resultado.rejectValue("email", "negocio", ex.getMessage());
            return "registro";
        }
        redirect.addFlashAttribute("exito", "Cuenta creada. Ya puede iniciar sesión con " + form.getEmail().trim() + ".");
        return "redirect:/login";
    }
}
