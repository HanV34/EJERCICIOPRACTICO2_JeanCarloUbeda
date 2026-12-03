package com.kratos.cine.controllers;

import com.kratos.cine.forms.ContactoForm;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ContactoController {

    private static final List<String> ASUNTOS = List.of(
            "Consulta sobre la cartelera",
            "Reservas y entradas",
            "Eventos privados y grupos",
            "Sugerencias",
            "Otro");

    @ModelAttribute("asuntos")
    public List<String> asuntos() {
        return ASUNTOS;
    }

    @GetMapping("/contacto")
    public String formulario(Model model) {
        if (!model.containsAttribute("contactoForm")) {
            model.addAttribute("contactoForm", new ContactoForm());
        }
        return "contacto";
    }

    @PostMapping("/contacto")
    public String enviar(@Valid @ModelAttribute("contactoForm") ContactoForm form,
                         BindingResult resultado,
                         RedirectAttributes redirect) {
        if (!ASUNTOS.contains(form.getAsunto())) {
            resultado.rejectValue("asunto", "invalido", "Seleccione un asunto de la lista.");
        }
        if (resultado.hasErrors()) {
            return "contacto";
        }
        redirect.addFlashAttribute("contactoEnviado", true);
        redirect.addFlashAttribute("nombreContacto", form.getNombre().trim());
        redirect.addFlashAttribute("asuntoContacto", form.getAsunto());
        redirect.addFlashAttribute("emailContacto", form.getEmail().trim());
        return "redirect:/contacto";
    }
}
