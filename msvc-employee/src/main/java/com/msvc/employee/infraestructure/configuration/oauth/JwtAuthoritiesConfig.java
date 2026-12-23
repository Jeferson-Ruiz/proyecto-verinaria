package com.msvc.employee.infraestructure.configuration.oauth;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

@Configuration
public class JwtAuthoritiesConfig {

    private static final String AUTHORITIES_CLAIM = "authorities";

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter areasConverter = new JwtGrantedAuthoritiesConverter();
        areasConverter.setAuthoritiesClaimName(AUTHORITIES_CLAIM);
        areasConverter.setAuthorityPrefix("");
        JwtGrantedAuthoritiesConverter scopesConverter = new JwtGrantedAuthoritiesConverter();
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> Stream.concat(
                areasConverter.convert(jwt).stream(),
                scopesConverter.convert(jwt).stream())
                .toList());
        return converter;
    }

    @Bean
    GrantedAuthoritiesMapper grantedAuthoritiesMapper() {
        return authorities -> Stream.concat(
                authorities.stream(),
                authorities.stream()
                        .filter(OidcUserAuthority.class::isInstance)
                        .map(OidcUserAuthority.class::cast)
                        .flatMap(JwtAuthoritiesConfig::authoritiesFrom))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private static Stream<GrantedAuthority> authoritiesFrom(OidcUserAuthority authority) {
        Object claim = authority.getIdToken().getClaims().get(AUTHORITIES_CLAIM);
        if (claim instanceof Collection<?> values) {
            return values.stream()
                    .map(String::valueOf)
                    .map(SimpleGrantedAuthority::new);
        }
        return Stream.empty();
    }
}