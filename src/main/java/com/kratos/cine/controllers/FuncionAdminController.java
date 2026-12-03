package com.kratos.cine.controllers;

import com.kratos.cine.domain.Funcion;
import com.kratos.cine.domain.Pelicula;
import com.kratos.cine.service.FuncionService;
import com.kratos.cine.service.PeliculaService;
import com.kratos.cine.service.ReglaNegocioException;
import com.kratos.cine.service.ReservaService;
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
@RequestMapping("/admin/funciones")
public class FuncionAdminController {

    private final FuncionService funcionService;
    private final PeliculaService peliculaService;
    private final ReservaService reservaService;

    public FuncionAdminController(FuncionService funcionService, PeliculaService peliculaService,
                                  ReservaService reservaService) {
        this.funcionService = funcionService;
        this.peliculaService = peliculaService;
        this.reservaService = reservaService;
    }

    @GetMapping
    public String listar(Model model) {
        var funciones = funcionService.listar();
        model.addAttribute("funciones", funciones);
        model.addAttribute("disponibles", funcionService.entradasDisponiblesPorFuncion(funciones));
        return "admin/funciones/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        Funcion funcion = new Funcion();
        funcion.setPelicula(new Pelicula());
        model.addAttribute("funcion", funcion);
        cargarPeliculas(model);
        return "admin/funciones/formulario";
    }

    @GetMapping("/{id}")
    public String consultar(@PathVariable Long id, Model model) {
        Funcion funcion = funcionService.buscar(id);
        model.addAttribute("funcion", funcion);
        model.addAttribute("vendidas", funcionService.entradasVendidas(id));
        model.addAttribute("disponibles", funcionService.entradasDisponibles(funcion));
        model.addAttribute("reservas", reservaService.listarPorFuncion(id));
        return "admin/funciones/detalle";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("funcion", funcionService.buscar(id));
        model.addAttribute("tieneReservas", funcionService.tieneReservas(id));
        cargarPeliculas(model);
        return "admin/funciones/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("funcion") Funcion funcion,
                          BindingResult resultado,
                          Model model,
                          RedirectAttributes redirect) {
        if (funcion.getPelicula() == null || funcion.getPelicula().getId() == null) {
            resultado.rejectValue("pelicula.id", "requerido", "Seleccione una película.");
        }
        if (!resultado.hasErrors()) {
            try {
                boolean esNueva = funcion.getId() == null;
                Funcion guardada = funcionService.guardar(funcion);
                redirect.addFlashAttribute("exito", "Función " + (esNueva ? "creada" : "actualizada")
                        + " correctamente.");
                return "redirect:/admin/funciones/" + guardada.getId();
            } catch (ReglaNegocioException ex) {
                resultado.reject("negocio", ex.getMessage());
            }
        }
        if (funcion.getId() != null) {
            model.addAttribute("tieneReservas", funcionService.tieneReservas(funcion.getId()));
        }
        cargarPeliculas(model);
        return "admin/funciones/formulario";
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable Long id, RedirectAttributes redirect) {
        funcionService.desactivar(id);
        redirect.addFlashAttribute("exito", "Función desactivada. Su historial de reservas se conserva.");
        return "redirect:/admin/funciones";
    }

    @PostMapping("/{id}/activar")
    public String activar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            funcionService.activar(id);
            redirect.addFlashAttribute("exito", "Función activada nuevamente.");
        } catch (ReglaNegocioException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/funciones";
    }

    private void cargarPeliculas(Model model) {
        model.addAttribute("peliculas", peliculaService.listar());
    }
}
