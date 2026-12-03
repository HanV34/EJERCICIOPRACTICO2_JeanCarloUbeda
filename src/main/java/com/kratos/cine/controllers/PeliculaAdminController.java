package com.kratos.cine.controllers;

import com.kratos.cine.domain.Pelicula;
import com.kratos.cine.service.FuncionService;
import com.kratos.cine.service.PeliculaService;
import jakarta.validation.Valid;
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
@RequestMapping("/admin/peliculas")
public class PeliculaAdminController {

    private final PeliculaService peliculaService;
    private final FuncionService funcionService;

    public PeliculaAdminController(PeliculaService peliculaService, FuncionService funcionService) {
        this.peliculaService = peliculaService;
        this.funcionService = funcionService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("peliculas", peliculaService.listar());
        return "admin/peliculas/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("pelicula", new Pelicula());
        return "admin/peliculas/formulario";
    }

    @GetMapping("/{id}")
    public String consultar(@PathVariable Long id, Model model) {
        model.addAttribute("pelicula", peliculaService.buscar(id));
        model.addAttribute("funciones", funcionService.listarPorPelicula(id));
        return "admin/peliculas/detalle";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("pelicula", peliculaService.buscar(id));
        return "admin/peliculas/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("pelicula") Pelicula pelicula,
                          BindingResult resultado,
                          RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            return "admin/peliculas/formulario";
        }
        boolean esNueva = pelicula.getId() == null;
        Pelicula guardada = peliculaService.guardar(pelicula);
        redirect.addFlashAttribute("exito", "Película \"" + guardada.getTitulo() + "\" "
                + (esNueva ? "creada." : "actualizada."));
        return "redirect:/admin/peliculas/" + guardada.getId();
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable Long id, RedirectAttributes redirect) {
        peliculaService.desactivar(id);
        redirect.addFlashAttribute("exito", "Película desactivada: ya no aparece en la cartelera. "
                + "Sus funciones y reservas se conservan.");
        return "redirect:/admin/peliculas";
    }

    @PostMapping("/{id}/activar")
    public String activar(@PathVariable Long id, RedirectAttributes redirect) {
        peliculaService.activar(id);
        redirect.addFlashAttribute("exito", "Película activada nuevamente.");
        return "redirect:/admin/peliculas";
    }
}
