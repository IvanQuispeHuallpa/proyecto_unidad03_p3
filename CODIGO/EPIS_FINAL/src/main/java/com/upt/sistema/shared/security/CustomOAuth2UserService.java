package com.upt.sistema.shared.security;

import com.upt.sistema.modules.objetos.model.UsuarioLogin;
import com.upt.sistema.modules.objetos.repository.UsuarioLoginRepository;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UsuarioLoginRepository usuarioLoginRepository;

    public CustomOAuth2UserService(UsuarioLoginRepository usuarioLoginRepository) {
        this.usuarioLoginRepository = usuarioLoginRepository;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);
        String email = extractEmail(oauth2User);
        if (email == null || email.isBlank()) {
            throw new OAuth2AuthenticationException(new OAuth2Error("missing_email"), "No se pudo recuperar el correo del proveedor externo.");
        }
        String emailLower = email.trim().toLowerCase();
        if (!emailLower.endsWith("@virtual.upt.pe") && !emailLower.endsWith("@upt.pe")) {
            throw new OAuth2AuthenticationException(new OAuth2Error("invalid_domain"), "Debe ingresar con su correo institucional @virtual.upt.pe o @upt.pe");
        }
        UsuarioLogin login = usuarioLoginRepository.findByUsername(emailLower)
                .orElseThrow(() -> new OAuth2AuthenticationException(new OAuth2Error("user_not_found"), "El correo " + emailLower + " no esta registrado en el sistema."));
        if (!Boolean.TRUE.equals(login.getActivo())) {
            throw new OAuth2AuthenticationException(new OAuth2Error("user_inactive"), "El acceso para la cuenta " + emailLower + " se encuentra inactivo.");
        }
        String rol = login.getUsuario().getTipoUsuario().toUpperCase();
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + rol));
        return new DefaultOAuth2User(authorities, oauth2User.getAttributes(), "email");
    }

    private String extractEmail(OAuth2User oauth2User) {
        Map<String, Object> attrs = oauth2User.getAttributes();
        if (attrs.containsKey("preferred_username")) return (String) attrs.get("preferred_username");
        if (attrs.containsKey("email")) return (String) attrs.get("email");
        if (attrs.containsKey("mail")) return (String) attrs.get("mail");
        return null;
    }
}
