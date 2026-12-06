package com.envaplas.envacontrol.controller;

import com.envaplas.envacontrol.dto.ClienteForm;
import com.envaplas.envacontrol.model.Cliente;
import com.envaplas.envacontrol.model.TipoDocumento;
import com.envaplas.envacontrol.service.ClienteService;
import com.envaplas.envacontrol.service.ReglaNegocioException;
import jakarta.validation.Valid;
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

/** HU-02: clientes. */
@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @GetMapping
    public String lista(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("titulo", "Clientes");
        model.addAttribute("q", q);
        model.addAttribute("clientes", service.buscar(q));
        return "clientes/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new ClienteForm());
        prepararForm(model, "/clientes", "Nuevo cliente");
        return "clientes/form";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") ClienteForm form, BindingResult result,
                        Model model, RedirectAttributes ra) {
        if (!result.hasErrors()) {
            try {
                Cliente c = service.crear(form);
                ra.addFlashAttribute("ok", "Cliente " + c.getNombre() + " registrado.");
                return "redirect:/clientes";
            } catch (ReglaNegocioException e) {
                e.aplicarA(result);
            }
        }
        prepararForm(model, "/clientes", "Nuevo cliente");
        return "clientes/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Cliente c = service.obtener(id);
        model.addAttribute("form", ClienteForm.desde(c));
        prepararForm(model, "/clientes/" + id, "Editar cliente");
        return "clientes/form";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") ClienteForm form,
                             BindingResult result, Model model, RedirectAttributes ra) {
        if (!result.hasErrors()) {
            try {
                Cliente c = service.actualizar(id, form);
                ra.addFlashAttribute("ok", "Cliente " + c.getNombre() + " actualizado.");
                return "redirect:/clientes";
            } catch (ReglaNegocioException e) {
                e.aplicarA(result);
            }
        }
        prepararForm(model, "/clientes/" + id, "Editar cliente");
        return "clientes/form";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, RedirectAttributes ra) {
        Cliente c = service.cambiarEstado(id);
        ra.addFlashAttribute("ok", "Cliente " + c.getNombre() + (c.isActivo() ? " activado." : " desactivado."));
        return "redirect:/clientes";
    }

    private void prepararForm(Model model, String accion, String titulo) {
        model.addAttribute("titulo", titulo);
        model.addAttribute("accion", accion);
        model.addAttribute("tiposDocumento", TipoDocumento.values());
    }
}
