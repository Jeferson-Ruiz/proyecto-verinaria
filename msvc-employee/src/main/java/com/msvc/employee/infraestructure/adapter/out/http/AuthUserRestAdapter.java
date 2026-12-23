package com.msvc.employee.infraestructure.adapter.out.http;

import com.msvc.employee.domain.models.WorkSpace;
import com.msvc.employee.domain.port.out.AuthUserNotifierPort;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.RestClient;

@Component
public class AuthUserRestAdapter implements AuthUserNotifierPort {

    private static final Logger log = LoggerFactory.getLogger(AuthUserRestAdapter.class);
    private static final String SERVICE_CLIENT = "auth-user-service";

    private final RestClient restClient;
    private final OAuth2AuthorizedClientManager authorizedClientManager;

    public AuthUserRestAdapter(RestClient oauthRestClient,
            OAuth2AuthorizedClientManager authorizedClientManager) {
        this.restClient = oauthRestClient;
        this.authorizedClientManager = authorizedClientManager;
    }

    @Override
    public void authNotify(AuthUserData userData) {
        notifyOauth(userData.empleadoId(), "notificar el alta", HttpMethod.POST,
                "/auth-user", MediaType.APPLICATION_JSON, userData);
    }

    @Override
    public void updateEmail(Long employeeId, String email) {
        notifyOauth(employeeId, "actualizar el email", HttpMethod.PATCH,
                "/auth-user/update-email/{empleadoId}", MediaType.TEXT_PLAIN, email);
    }

    @Override
    public void updateAreas(Long employeeId, Set<WorkSpace> areas) {
        notifyOauth(employeeId, "actualizar las areas", HttpMethod.PATCH,
                "/auth-user/update-areas/{empleadoId}", MediaType.APPLICATION_JSON, areas);
    }

    @Override
    public void updateEnabled(Long employeeId, boolean enabled) {
        notifyOauth(employeeId, "actualizar el estado", HttpMethod.PATCH,
                "/auth-user/update-enabled/{empleadoId}", MediaType.APPLICATION_JSON, enabled);
    }

    // helpers
    private void notifyOauth(Long employeeId, String action, HttpMethod method,
            String uri, MediaType contentType, Object body) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send(employeeId, action, method, uri, contentType, body);
                }
            });
            return;
        }
        send(employeeId, action, method, uri, contentType, body);
    }

    private void send(Long employeeId, String action, HttpMethod method, String uri, MediaType contentType, Object body) {

        OAuth2AuthorizedClient authorized = authorizedClientManager.authorize(
                OAuth2AuthorizeRequest.withClientRegistrationId(SERVICE_CLIENT)
                        .principal(SERVICE_CLIENT)
                        .build());
        if (authorized == null) {
            throw new IllegalStateException(
                    "No se pudo obtener token para " + SERVICE_CLIENT);
        }

        try {
            restClient.method(method)
                    .uri(uri, employeeId)
                    .header(HttpHeaders.AUTHORIZATION,
                            "Bearer " + authorized.getAccessToken().getTokenValue())
                    .contentType(contentType)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ex) {
            log.error("No se pudo {} en oauth del empleado {}", action, employeeId, ex);
        }
    }
}
