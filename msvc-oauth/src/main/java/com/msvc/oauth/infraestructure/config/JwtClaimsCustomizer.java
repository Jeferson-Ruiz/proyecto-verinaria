package com.msvc.oauth.infraestructure.config;

import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.stereotype.Component;
import com.msvc.oauth.domain.models.Area;
import com.msvc.oauth.infraestructure.adapter.out.security.AuthUserPrincipal;

@Component
public class JwtClaimsCustomizer implements OAuth2TokenCustomizer<JwtEncodingContext> {

    @Override
    public void customize(JwtEncodingContext context) {
        boolean accessToken = OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType());
        boolean idToken = "id_token".equals(context.getTokenType().getValue());
        if (!accessToken && !idToken) {
            return;
        }

        Authentication principal = context.getPrincipal();
        if (!(principal.getPrincipal() instanceof AuthUserPrincipal user)) {
            return;
        }

        Set<String> authorities = user.getAreas().stream()
                .map(Area::name)
                .collect(Collectors.toUnmodifiableSet());

        context.getClaims()
                .claim("empleadoId", user.getEmpleadoId())
                .claim("authorities", authorities);
    }
}