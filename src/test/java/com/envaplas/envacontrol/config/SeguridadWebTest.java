package com.envaplas.envacontrol.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.envaplas.envacontrol.controller.ClienteController;
import com.envaplas.envacontrol.service.ClienteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/** HU-08: reglas de acceso por rol. No necesita base de datos. */
@WebMvcTest(ClienteController.class)
@Import(SecurityConfig.class)
class SeguridadWebTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    ClienteService clienteService;

    @Test
    void sinSesionRedirigeAlLogin() throws Exception {
        mvc.perform(get("/clientes"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(roles = "VENTAS")
    void ventasPuedeVerClientes() throws Exception {
        mvc.perform(get("/clientes")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void administradorPuedeVerClientes() throws Exception {
        mvc.perform(get("/clientes")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ALMACEN")
    void almacenNoPuedeVerClientes() throws Exception {
        mvc.perform(get("/clientes")).andExpect(status().isForbidden());
    }
}
