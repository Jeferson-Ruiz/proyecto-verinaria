package com.msvc.healt.infraestructer.adapter.employee.out.http;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.msvc.healt.domain.port.out.EmployeePort;

@Component
public class EmployeeHttpAdapter implements EmployeePort {

    private static final Logger log = LoggerFactory.getLogger(EmployeeHttpAdapter.class);
    private static final String SERVICE_CLIENT = "healt-service";

    private final RestClient restClient;
    private final OAuth2AuthorizedClientManager authorizedClientManager;

    public EmployeeHttpAdapter(RestClient restClient,
            OAuth2AuthorizedClientManager authorizedClientManager) {
        this.restClient = restClient;
        this.authorizedClientManager = authorizedClientManager;
    }

    @Override
    public Optional<String> findFullNameByCode(String code) {
        try {
            String fullName = restClient.get()
                    .uri("/employee/code?code={code}", code)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token())
                    .retrieve()
                    .body(String.class);
            return Optional.ofNullable(fullName).filter(name -> !name.isBlank());
        } catch (Exception e) {
            log.error("No se pudo obtener el nombre del empleado {}", code, e);
            return Optional.empty();
        }
    }

    private String token() {
        OAuth2AuthorizedClient authorized = authorizedClientManager.authorize(
                OAuth2AuthorizeRequest.withClientRegistrationId(SERVICE_CLIENT)
                        .principal(SERVICE_CLIENT)
                        .build());
        if (authorized == null) {
            throw new IllegalStateException("No se pudo obtener token para " + SERVICE_CLIENT);
        }
        return authorized.getAccessToken().getTokenValue();
    }
}
