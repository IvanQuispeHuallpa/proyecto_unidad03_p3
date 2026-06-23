package com.upt.sistema.shared.security;

import com.upt.sistema.modules.objetos.model.UsuarioLogin;
import com.upt.sistema.modules.objetos.repository.UsuarioLoginRepository;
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
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   CustomOAuth2UserService customOAuth2UserService) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/css/**", "/js/**", "/img/**", "/images/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/sista", "/sista/**").hasAnyRole("ADMIN", "TUTOR")
                        .requestMatchers("/rsu", "/rsu/**").hasAnyRole("ADMIN", "TUTOR", "ALUMNO")
                        .requestMatchers("/tutoria/seguimiento", "/tutoria/citacion", "/tutoria/entrevista", "/tutoria/inasistencia",
                                "/tutoria/justificacion/revisar", "/tutoria/charla", "/tutoria/comunicado")
                        .hasAnyRole("ADMIN", "TUTOR")
                        .requestMatchers("/tutoria/calificaciones", "/tutoria/calificaciones/**").hasAnyRole("ADMIN", "DOCENTE")
                        .requestMatchers("/tutoria", "/tutoria/**").hasAnyRole("ADMIN", "TUTOR", "DOCENTE", "ALUMNO")
                        .requestMatchers("/uploads/**")
                        .authenticated()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .failureUrl("/login?error=true")
                        .defaultSuccessUrl("/dashboard", true)
                        .permitAll())
                .oauth2Login(oauth -> oauth
                        .loginPage("/login")
                        .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
                        .successHandler((request, response, authentication) ->
                                response.sendRedirect(request.getContextPath() + "/dashboard"))
                        .failureHandler((request, response, exception) -> {
                            request.getSession().setAttribute("OAUTH2_AUTH_ERROR", exception.getMessage());
                            response.sendRedirect(request.getContextPath() + "/login?error=oauth2");
                        })
                        .permitAll())
                .logout(logout -> logout
                        .deleteCookies("JSESSIONID")
                        .invalidateHttpSession(true)
                        .logoutSuccessUrl("/login?logout=true")
                        .permitAll())
                .exceptionHandling(ex -> ex.accessDeniedPage("/acceso-denegado"));
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(UsuarioLoginRepository usuarioLoginRepository) {
        return username -> {
            if (username == null || (!username.toLowerCase().endsWith("@virtual.upt.pe") && !username.toLowerCase().endsWith("@upt.pe"))) {
                throw new UsernameNotFoundException("Debe ingresar con su correo institucional @virtual.upt.pe o @upt.pe");
            }
            UsuarioLogin login = usuarioLoginRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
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
