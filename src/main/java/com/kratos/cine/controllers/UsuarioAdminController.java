package com.kratos.cine.controllers;

import com.kratos.cine.domain.Usuario;
import com.kratos.cine.forms.UsuarioForm;
import com.kratos.cine.service.ReglaNegocioException;
import com.kratos.cine.service.ReservaService;
import com.kratos.cine.service.UsuarioService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/usuarios")
public class UsuarioAdminController {

    private final UsuarioService usuarioService;
    private final ReservaService reservaService;

    public UsuarioAdminController(UsuarioService usuarioService, ReservaService reservaService) {
        this.usuarioService = usuarioService;
        this.reservaService = reservaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        return "admin/usuarios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuarioForm", new UsuarioForm());
        model.addAttribute("roles", usuarioService.listarRoles());
        return "admin/usuarios/formulario";
    }

    @GetMapping("/{id}")
    public String consultar(@PathVariable Long id, Model model) {
        Usuario usuario = usuarioService.buscar(id);
        model.addAttribute("usuario", usuario);
        model.addAttribute("reservas", reservaService.listarPropias(usuario.getEmail()));
        return "admin/usuarios/detalle";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("usuarioForm", usuarioService.aFormulario(usuarioService.buscar(id)));
        model.addAttribute("roles", usuarioService.listarRoles());
        return "admin/usuarios/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("usuarioForm") UsuarioForm form,
                          BindingResult resultado,
                          Principal principal,
                          Model model,
                          RedirectAttributes redirect) {
        boolean esNuevo = form.getId() == null;
        if (esNuevo && (form.getPassword() == null || form.getPassword().isBlank())) {
            resultado.rejectValue("password", "requerido", "La contraseña es obligatoria para una cuenta nueva.");
        }
        if (form.getPassword() != null && !form.getPassword().isBlank() && form.getPassword().length() < 8) {
            resultado.rejectValue("password", "corta", "La contraseña debe tener al menos 8 caracteres.");
        }
        if (!resultado.hasErrors()) {
            try {
                Usuario guardado = esNuevo
                        ? usuarioService.crear(form)
                        : usuarioService.actualizar(form.getId(), form, principal.getName());
                redirect.addFlashAttribute("exito", "Usuario " + guardado.getEmail() + " "
                        + (esNuevo ? "creado." : "actualizado."));
                return "redirect:/admin/usuarios/" + guardado.getId();
            } catch (ReglaNegocioException ex) {
                resultado.reject("negocio", ex.getMessage());
            }
        }
        model.addAttribute("roles", usuarioService.listarRoles());
        return "admin/usuarios/formulario";
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            usuarioService.desactivar(id, principal.getName());
            redirect.addFlashAttribute("exito", "Usuario desactivado: ya no puede iniciar sesión.");
        } catch (ReglaNegocioException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/{id}/activar")
    public String activar(@PathVariable Long id, RedirectAttributes redirect) {
        usuarioService.activar(id);
        redirect.addFlashAttribute("exito", "Usuario activado nuevamente.");
        return "redirect:/admin/usuarios";
    }
}
