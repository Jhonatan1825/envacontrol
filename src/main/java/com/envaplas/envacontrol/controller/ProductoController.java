package com.envaplas.envacontrol.controller;

import com.envaplas.envacontrol.dto.PresentacionForm;
import com.envaplas.envacontrol.dto.ProductoForm;
import com.envaplas.envacontrol.model.Producto;
import com.envaplas.envacontrol.model.TipoPresentacion;
import com.envaplas.envacontrol.model.TipoProducto;
import com.envaplas.envacontrol.service.ProductoService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HU-01: productos y presentaciones. */
@Controller
@RequestMapping("/productos")
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("titulo", "Productos");
        model.addAttribute("productos", service.listar());
        return "productos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new ProductoForm());
        prepararForm(model, "/productos", "Nuevo producto");
        return "productos/form";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") ProductoForm form, BindingResult result,
                        Model model, RedirectAttributes ra) {
        validarCruzado(form, result);
        if (!result.hasErrors()) {
            try {
                Producto p = service.crear(form);
                ra.addFlashAttribute("ok", "Producto " + p.getCodigo() + " registrado. Agregue sus presentaciones.");
                return "redirect:/productos/" + p.getId();
            } catch (ReglaNegocioException e) {
                e.aplicarA(result);
            }
        }
        prepararForm(model, "/productos", "Nuevo producto");
        return "productos/form";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        cargarDetalle(model, id);
        model.addAttribute("presentacionForm", new PresentacionForm());
        return "productos/detalle";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Producto p = service.obtener(id);
        model.addAttribute("form", ProductoForm.desde(p));
        prepararForm(model, "/productos/" + id, "Editar " + p.getCodigo());
        return "productos/form";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") ProductoForm form,
                             BindingResult result, Model model, RedirectAttributes ra) {
        validarCruzado(form, result);
        if (!result.hasErrors()) {
            try {
                Producto p = service.actualizar(id, form);
                ra.addFlashAttribute("ok", "Producto " + p.getCodigo() + " actualizado.");
                return "redirect:/productos/" + id;
            } catch (ReglaNegocioException e) {
                e.aplicarA(result);
            }
        }
        prepararForm(model, "/productos/" + id, "Editar producto");
        return "productos/form";
    }

    @PostMapping("/{id}/presentaciones")
    public String agregarPresentacion(@PathVariable Long id,
                                      @Valid @ModelAttribute("presentacionForm") PresentacionForm form,
                                      BindingResult result, Model model, RedirectAttributes ra) {
        if (!result.hasErrors()) {
            try {
                service.agregarPresentacion(id, form);
                ra.addFlashAttribute("ok", "Presentación agregada.");
                return "redirect:/productos/" + id;
            } catch (ReglaNegocioException e) {
                e.aplicarA(result);
            }
        }
        cargarDetalle(model, id);
        return "productos/detalle";
    }

    private void cargarDetalle(Model model, Long id) {
        Producto p = service.obtener(id);
        model.addAttribute("titulo", p.getCodigo());
        model.addAttribute("producto", p);
        model.addAttribute("tiposPresentacion", TipoPresentacion.values());
    }

    private void prepararForm(Model model, String accion, String titulo) {
        model.addAttribute("titulo", titulo);
        model.addAttribute("accion", accion);
        model.addAttribute("tipos", TipoProducto.values());
    }

    /** CA1/CA2: la botella exige capacidad y la tapa exige color. */
    private void validarCruzado(ProductoForm f, BindingResult result) {
        if (f.getTipo() == TipoProducto.BOTELLA && f.getCapacidadMl() == null && !result.hasFieldErrors("capacidadMl")) {
            result.rejectValue("capacidadMl", "requerido", "La capacidad en ml es obligatoria para botellas");
        }
        if (f.getTipo() == TipoProducto.TAPA && (f.getColorTapa() == null || f.getColorTapa().isBlank())) {
            result.rejectValue("colorTapa", "requerido", "El color es obligatorio para tapas");
        }
    }
}
