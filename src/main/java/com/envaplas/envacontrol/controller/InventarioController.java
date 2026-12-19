package com.envaplas.envacontrol.controller;

import com.envaplas.envacontrol.dto.IngresoForm;
import com.envaplas.envacontrol.dto.SalidaForm;
import com.envaplas.envacontrol.service.InventarioService;
import com.envaplas.envacontrol.service.ProductoService;
import com.envaplas.envacontrol.service.ReglaNegocioException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HU-05: stock actual e ingresos de producción. */
@Controller
@RequestMapping("/inventario")
public class InventarioController {

    private final InventarioService inventario;
    private final ProductoService productoService;

    public InventarioController(InventarioService inventario, ProductoService productoService) {
        this.inventario = inventario;
        this.productoService = productoService;
    }

    /** CA4: el stock actualizado se ve de inmediato en este listado. */
    @GetMapping
    public String stock(Model model) {
        model.addAttribute("titulo", "Inventario");
        model.addAttribute("productos", productoService.listar());
        model.addAttribute("movimientos", inventario.ultimosMovimientos(10));
        return "inventario/index";
    }

    @GetMapping("/ingreso")
    public String nuevoIngreso(Model model) {
        model.addAttribute("form", new IngresoForm());
        cargarIngreso(model);
        return "inventario/ingreso";
    }

    @PostMapping("/ingreso")
    public String registrarIngreso(@Valid @ModelAttribute("form") IngresoForm form, BindingResult result,
                                   Model model, RedirectAttributes ra) {
        if (!result.hasErrors()) {
            try {
                var m = inventario.registrarIngreso(form);
                ra.addFlashAttribute("ok", "Ingreso registrado: +" + m.getUnidades() + " unidades. Stock actual: "
                        + m.getStockResultante() + " unidades.");
                return "redirect:/inventario";
            } catch (ReglaNegocioException e) {
                e.aplicarA(result);
            }
        }
        cargarIngreso(model);
        return "inventario/ingreso";
    }

    /** HU-06: formulario para registrar una salida de almacén. */
    @GetMapping("/salida")
    public String nuevaSalida(Model model) {
        model.addAttribute("form", new SalidaForm());
        model.addAttribute("titulo", "Registrar salida");
        model.addAttribute("presentaciones", productoService.listarPresentaciones());
        return "inventario/salida";
    }

    @PostMapping("/salida")
    public String registrarSalida(@Valid @ModelAttribute("form") SalidaForm form, BindingResult result,
                                  Model model, RedirectAttributes ra) {
        if (!result.hasErrors()) {
            try {
                var m = inventario.registrarSalida(form);
                ra.addFlashAttribute("ok", "Salida registrada: -" + m.getUnidades()
                        + " unidades. Stock actual: " + m.getStockResultante() + " unidades.");
                return "redirect:/inventario";
            } catch (ReglaNegocioException e) {
                e.aplicarA(result);
            }
        }
        model.addAttribute("titulo", "Registrar salida");
        model.addAttribute("presentaciones", productoService.listarPresentaciones());
        return "inventario/salida";
    }

    /** HU-06: kardex filtrado por producto. */
    @GetMapping("/kardex/{productoId}")
    public String kardex(@PathVariable Long productoId, Model model) {
        var producto = productoService.obtener(productoId);
        model.addAttribute("titulo", "Kardex " + producto.getCodigo());
        model.addAttribute("producto", producto);
        model.addAttribute("movimientos", inventario.kardex(productoId));
        return "inventario/kardex";
    }

    /** HU-07: listado de productos con stock actual menor o igual al mínimo configurado. */
    @GetMapping("/alertas")
    public String alertas(Model model) {
        model.addAttribute("titulo", "Alertas de stock mínimo");
        model.addAttribute("productos", inventario.productosEnAlerta());
        return "inventario/alertas";
    }

    private void cargarIngreso(Model model) {
        model.addAttribute("titulo", "Registrar ingreso");
        model.addAttribute("presentaciones", productoService.listarPresentaciones());
    }
}
