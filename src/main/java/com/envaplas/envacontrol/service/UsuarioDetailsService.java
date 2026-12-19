package com.envaplas.envacontrol.service;

import com.envaplas.envacontrol.model.Usuario;
import com.envaplas.envacontrol.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** HU-08: carga el usuario desde MySQL para que Spring Security valide la clave y asigne el rol. */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarios;

    public UsuarioDetailsService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario u = usuarios.findByUsername(username == null ? "" : username.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        return User.withUsername(u.getUsername())
                .password(u.getClaveHash())
                .roles(u.getRol().name())      // Spring le antepone ROLE_
                .disabled(!u.isActivo())       // un usuario desactivado no puede entrar
                .build();
    }
}
