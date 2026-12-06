package com.envaplas.envacontrol.controller;

import com.envaplas.envacontrol.dto.PrecioForm;
import com.envaplas.envacontrol.service.ClienteService;
import com.envaplas.envacontrol.service.PrecioService;
import com.envaplas.envacontrol.service.ProductoService;
import com.envaplas.envacontrol.service.ReglaNegocioException;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HU-03 (precio por cliente) y HU-04 (historial). */
@Controller
@RequestMapping("/precios")
public class PrecioController {

    private final PrecioService precioService;
    private final ClienteService clienteService;
    private final ProductoService productoService;

    public PrecioController(PrecioService precioService, ClienteService clienteService, ProductoService productoService) {
        this.precioService = precioService;
        this.clienteService = clienteService;
        this.productoService = productoService;
    }

    @GetMapping
    public String index(@RequestParam(required = false) Long clienteId, Model model) {
        PrecioForm form = new PrecioForm();
        form.setClienteId(clienteId);
        form.setVigenteDesde(LocalDate.now());
        model.addAttribute("form", form);
        cargarPagina(model, clienteId);
        return "precios/index";
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("form") PrecioForm form, BindingResult result,
                            Model model, RedirectAttributes ra) {
        if (!result.hasErrors()) {
            try {
                precioService.registrar(form);
                ra.addFlashAttribute("ok", "Precio registrado. Ya es el precio vigente del cliente.");
                return "redirect:/precios?clienteId=" + form.getClienteId();
            } catch (ReglaNegocioException e) {
                e.aplicarA(result);
            }
        }
        cargarPagina(model, form.getClienteId());
        return "precios/index";
    }

    /** HU-04: historial de precios de un cliente, con filtros opcionales. */
    @GetMapping("/historial")
    public String historial(@RequestParam(required = false) Long clienteId,
                            @RequestParam(required = false) Long productoId,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                            Model model) {
        model.addAttribute("titulo", "Historial de precios");
        model.addAttribute("clientes", clienteService.listarTodos());
        model.addAttribute("productos", productoService.listar());
        model.addAttribute("clienteId", clienteId);
        model.addAttribute("productoId", productoId);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        if (clienteId != null) {
            model.addAttribute("cliente", clienteService.obtener(clienteId));
            model.addAttribute("registros", precioService.historial(clienteId, productoId, desde, hasta));
        }
        return "precios/historial";
    }

    private void cargarPagina(Model model, Long clienteId) {
        model.addAttribute("titulo", "Precios por cliente");
        model.addAttribute("clientes", clienteService.listarTodos());
        model.addAttribute("presentaciones", productoService.listarPresentaciones());
        if (clienteId != null) {
            model.addAttribute("cliente", clienteService.obtener(clienteId));
            model.addAttribute("vigentes", precioService.vigentes(clienteId));
        }
    }
}
