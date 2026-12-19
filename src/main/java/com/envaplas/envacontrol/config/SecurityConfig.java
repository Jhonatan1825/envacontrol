package com.envaplas.envacontrol.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * HU-08: inicio de sesión con roles.
 * <ul>
 *   <li>ADMINISTRADOR: todo.</li>
 *   <li>VENTAS: clientes y precios; productos e inventario solo lectura.</li>
 *   <li>ALMACEN: productos e inventario (ingresos); no ve clientes ni precios (datos personales, Ley 29733).</li>
 * </ul>
 * Las reglas más específicas van primero: Spring Security aplica la primera que coincide.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String ADMIN = "ADMINISTRADOR";
    private static final String VENTAS = "VENTAS";
    private static final String ALMACEN = "ALMACEN";

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/error", "/css/**").permitAll()

                        // Clientes y precios: Ventas y Administrador
                        .requestMatchers("/clientes", "/clientes/**", "/precios", "/precios/**")
                        .hasAnyRole(ADMIN, VENTAS)

                        // Productos: ver = cualquier usuario; crear/editar = Almacén y Administrador
                        .requestMatchers(HttpMethod.GET, "/productos/nuevo", "/productos/*/editar")
                        .hasAnyRole(ADMIN, ALMACEN)
                        .requestMatchers(HttpMethod.POST, "/productos", "/productos/**")
                        .hasAnyRole(ADMIN, ALMACEN)
                        .requestMatchers(HttpMethod.GET, "/productos", "/productos/**").authenticated()

                        // Inventario: ver = cualquier usuario; registrar movimientos = Almacén y Administrador
                        .requestMatchers(HttpMethod.GET, "/inventario/ingreso", "/inventario/salida")
                        .hasAnyRole(ADMIN, ALMACEN)
                        .requestMatchers(HttpMethod.POST, "/inventario", "/inventario/**")
                        .hasAnyRole(ADMIN, ALMACEN)
                        .requestMatchers(HttpMethod.GET, "/inventario", "/inventario/**").authenticated()

                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll());
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
