package com.upt.objetos.config;

import com.upt.objetos.model.UsuarioLogin;
import com.upt.objetos.service.ApiClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/css/**", "/js/**", "/uploads/**", "/images/**").permitAll()
                        .requestMatchers("/objetos/confirmar/**", "/objetos/rechazar/**", "/entregas/nuevo/**", "/entregas/guardar", "/entregas/anular/**").hasRole("TUTOR")
                        .requestMatchers("/objetos/pendientes", "/objetos/editar/**", "/objetos/actualizar/**", "/entregas", "/historial/**").hasAnyRole("ADMIN", "DOCENTE", "TUTOR")
                        .requestMatchers("/objetos", "/objetos/**").authenticated()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .failureUrl("/login?error=true")
                        .defaultSuccessUrl("/objetos", true)
                        .permitAll())
                .logout(logout -> logout
                        .deleteCookies("JSESSIONID")
                        .invalidateHttpSession(true)
                        .logoutSuccessUrl("/login?logout=true")
                        .permitAll())
                .exceptionHandling(ex -> ex.accessDeniedPage("/acceso-denegado"))
                .headers(headers -> headers.frameOptions().disable());
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(ApiClient api) {
        return username -> {
            if (username == null || (!username.toLowerCase().endsWith("@virtual.upt.pe") && !username.toLowerCase().endsWith("@upt.pe"))) {
                throw new UsernameNotFoundException("Debe ingresar con su correo institucional @virtual.upt.pe o @upt.pe");
            }
            UsuarioLogin login = api.getUsuarioLoginByUsername(username);
            if (login == null) throw new UsernameNotFoundException("Usuario no encontrado: " + username);
            String rol = login.getUsuario().getTipoUsuario().toUpperCase();
            return User.withUsername(login.getUsername())
                    .password(login.getPasswordHash())
                    .roles(rol)
                    .accountLocked(!Boolean.TRUE.equals(login.getActivo()))
                    .disabled(!Boolean.TRUE.equals(login.getActivo()))
                    .build();
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
