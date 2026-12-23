package com.msvc.oauth.infraestructure.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.msvc.oauth.domain.models.Area;
import com.msvc.oauth.domain.models.AuthUser;
import com.msvc.oauth.infraestructure.adapter.out.security.AuthUserPrincipal;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;

class JwtClaimsCustomizerTest {

    private final JwtClaimsCustomizer customizer = new JwtClaimsCustomizer();

    @Test
    void customizeAccessTokenAddsEmpleadoIdAndAuthorities() {
        AuthUser user = new AuthUser(5L, "ana@mail.com", "hash", Set.of(Area.HEALTH), true);
        Authentication principal = new UsernamePasswordAuthenticationToken(new AuthUserPrincipal(user), null,
                List.of());
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder();
        JwtEncodingContext context = JwtEncodingContext.with(JwsHeader.with(SignatureAlgorithm.RS256), claims)
                .tokenType(OAuth2TokenType.ACCESS_TOKEN)
                .principal(principal)
                .build();

        customizer.customize(context);

        assertEquals(5L, (Long) claims.build().getClaim("empleadoId"));
        assertEquals(Set.of("HEALTH"), claims.build().getClaim("authorities"));
    }

    @Test
    void customizeRefreshTokenDoesNotAddClaims() {
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder().subject("ana@mail.com");
        JwtEncodingContext context = JwtEncodingContext.with(JwsHeader.with(SignatureAlgorithm.RS256), claims)
                .tokenType(OAuth2TokenType.REFRESH_TOKEN)
                .build();

        customizer.customize(context);

        assertNull(claims.build().getClaim("empleadoId"));
        assertNull(claims.build().getClaim("authorities"));
    }
}
