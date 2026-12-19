package com.envaplas.envacontrol.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.envaplas.envacontrol.model.Rol;
import com.envaplas.envacontrol.model.Usuario;
import com.envaplas.envacontrol.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

/** HU-08: el usuario se carga con su rol y un usuario desactivado no puede entrar. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UsuarioDetailsServiceTest {

    @Mock
    UsuarioRepository usuarios;

    @InjectMocks
    UsuarioDetailsService service;

    private Usuario usuario(String username, Rol rol, boolean activo) {
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setClaveHash("$2a$10$hashdeprueba");
        u.setNombre("Prueba");
        u.setRol(rol);
        u.setActivo(activo);
        return u;
    }

    @Test
    void usuarioActivoSeCargaConSuRol() {
        when(usuarios.findByUsername("almacen")).thenReturn(Optional.of(usuario("almacen", Rol.ALMACEN, true)));
        UserDetails d = service.loadUserByUsername("almacen");
        assertEquals("almacen", d.getUsername());
        assertTrue(d.isEnabled());
        assertTrue(d.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ALMACEN")));
    }

    @Test
    void usuarioDesactivadoQuedaDeshabilitado() {
        when(usuarios.findByUsername("ventas")).thenReturn(Optional.of(usuario("ventas", Rol.VENTAS, false)));
        assertFalse(service.loadUserByUsername("ventas").isEnabled());
    }

    @Test
    void usuarioInexistenteSeRechaza() {
        when(usuarios.findByUsername("fantasma")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("fantasma"));
    }
}
