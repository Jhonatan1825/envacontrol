package com.envaplas.envacontrol.controller;

import com.envaplas.envacontrol.repository.ClienteRepository;
import com.envaplas.envacontrol.repository.MovimientoStockRepository;
import com.envaplas.envacontrol.repository.ProductoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final ProductoRepository productos;
    private final ClienteRepository clientes;
    private final MovimientoStockRepository movimientos;

    public HomeController(ProductoRepository productos, ClienteRepository clientes, MovimientoStockRepository movimientos) {
        this.productos = productos;
        this.clientes = clientes;
        this.movimientos = movimientos;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("titulo", "Inicio");
        model.addAttribute("totalProductos", productos.count());
        model.addAttribute("totalClientes", clientes.count());
        model.addAttribute("totalMovimientos", movimientos.count());
        return "index";
    }
}
