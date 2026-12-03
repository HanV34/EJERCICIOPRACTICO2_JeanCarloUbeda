package com.kratos.cine.controllers;

import com.kratos.cine.domain.Funcion;
import com.kratos.cine.domain.Reserva;
import com.kratos.cine.forms.ReservaForm;
import com.kratos.cine.service.FuncionService;
import com.kratos.cine.service.RecursoNoEncontradoException;
import com.kratos.cine.service.ReglaNegocioException;
import com.kratos.cine.service.ReservaService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;
    private final FuncionService funcionService;

    public ReservaController(ReservaService reservaService, FuncionService funcionService) {
        this.reservaService = reservaService;
        this.funcionService = funcionService;
    }

    // Mis reservas: solo las del usuario autenticado.
    @GetMapping
    public String misReservas(Principal principal, Model model) {
        model.addAttribute("reservas", reservaService.listarPropias(principal.getName()));
        return "reservas/lista";
    }

    @GetMapping("/nueva")
    public String nueva(@RequestParam Long funcionId, Model model, RedirectAttributes redirect) {
        try {
            Funcion funcion = funcionService.buscarDisponibleParaReserva(funcionId);
            ReservaForm form = new ReservaForm();
            form.setFuncionId(funcionId);
            cargarDatosFuncion(model, funcion);
            model.addAttribute("reservaForm", form);
            return "reservas/nueva";
        } catch (ReglaNegocioException | RecursoNoEncontradoException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cartelera";
        }
    }

    @PostMapping
    public String reservar(@Valid @ModelAttribute("reservaForm") ReservaForm form,
                           BindingResult resultado,
                           Principal principal,
                           Model model,
                           RedirectAttributes redirect) {
        if (form.getFuncionId() == null) {
            redirect.addFlashAttribute("error", "Seleccione una función de la cartelera.");
            return "redirect:/cartelera";
        }
        if (!resultado.hasErrors()) {
            try {
                Reserva reserva = reservaService.reservar(principal.getName(), form.getFuncionId(), form.getCantidad());
                redirect.addFlashAttribute("exito", "¡Reserva confirmada! Apartamos " + reserva.getCantidad()
                        + " entrada(s) para \"" + reserva.getFuncion().getPelicula().getTitulo() + "\".");
                return "redirect:/reservas/" + reserva.getId();
            } catch (ReglaNegocioException ex) {
                resultado.rejectValue("cantidad", "negocio", ex.getMessage());
            } catch (RecursoNoEncontradoException ex) {
                redirect.addFlashAttribute("error", ex.getMessage());
                return "redirect:/cartelera";
            }
        }
        // Se vuelve a mostrar el formulario con los datos actualizados de la función.
        try {
            cargarDatosFuncion(model, funcionService.buscarDisponibleParaReserva(form.getFuncionId()));
        } catch (ReglaNegocioException | RecursoNoEncontradoException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cartelera";
        }
        return "reservas/nueva";
    }

    // Detalle: verifica que la reserva pertenezca al usuario autenticado.
    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("reserva", reservaService.buscarPropia(id, principal.getName()));
        return "reservas/detalle";
    }

    // Cancelar: también verifica titularidad dentro del servicio.
    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            Reserva reserva = reservaService.cancelarPropia(id, principal.getName());
            redirect.addFlashAttribute("exito", "Reserva #" + reserva.getId()
                    + " cancelada. Las entradas quedaron libres para otras personas.");
        } catch (ReglaNegocioException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/reservas";
    }

    private void cargarDatosFuncion(Model model, Funcion funcion) {
        model.addAttribute("funcion", funcion);
        model.addAttribute("disponibles", funcionService.entradasDisponibles(funcion));
    }
}
