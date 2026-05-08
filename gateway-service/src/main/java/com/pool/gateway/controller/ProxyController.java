package com.pool.gateway.controller;

import com.pool.gateway.config.GatewayProperties;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api")
public class ProxyController {
    private final RestClient restClient;
    private final GatewayProperties properties;

    public ProxyController(RestClient restClient, GatewayProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    @PostMapping("/auth/register")
    ResponseEntity<String> register(@RequestBody Map<String, Object> body) {
        return post(properties.authUrl() + "/auth/register", body, null);
    }

    @PostMapping("/auth/login")
    ResponseEntity<String> login(@RequestBody Map<String, Object> body) {
        return post(properties.authUrl() + "/auth/login", body, null);
    }

    @PostMapping("/tickets")
    ResponseEntity<String> buyTicket(@RequestBody Map<String, Object> body, @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return post(properties.ticketUrl() + "/tickets", body, authorization);
    }

    @GetMapping("/tickets/mine")
    ResponseEntity<String> mine(
            @RequestParam Map<String, String> params,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
            HttpServletRequest request
    ) {
        return get(properties.ticketUrl() + "/tickets/mine", params, authorization);
    }

    @GetMapping("/tickets/admin/all")
    ResponseEntity<String> all(
            @RequestParam Map<String, String> params,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization
    ) {
        return get(properties.ticketUrl() + "/tickets/admin/all", params, authorization);
    }

    @GetMapping("/pool/slots")
    ResponseEntity<String> poolSlots() {
        return restClient.get()
                .uri(properties.poolUrl() + "/pool/slots")
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new GatewayException(response.getStatusCode(), new String(response.getBody().readAllBytes()));
                })
                .toEntity(String.class);
    }

    private ResponseEntity<String> post(String url, Map<String, Object> body, String authorization) {
        return restClient.post()
                .uri(url)
                .headers(headers -> addAuthorization(headers, authorization))
                .body(body)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new GatewayException(response.getStatusCode(), new String(response.getBody().readAllBytes()));
                })
                .toEntity(String.class);
    }

    private ResponseEntity<String> get(String url, Map<String, String> params, String authorization) {
        String finalUrl = UriComponentsBuilder.fromHttpUrl(url)
                .queryParam("sortBy", params.getOrDefault("sortBy", "entryTime"))
                .queryParam("direction", params.getOrDefault("direction", "asc"))
                .toUriString();
        return restClient.get()
                .uri(finalUrl)
                .headers(headers -> addAuthorization(headers, authorization))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new GatewayException(response.getStatusCode(), new String(response.getBody().readAllBytes()));
                })
                .toEntity(String.class);
    }

    private void addAuthorization(HttpHeaders headers, String authorization) {
        if (authorization != null && !authorization.isBlank()) {
            headers.set(HttpHeaders.AUTHORIZATION, authorization);
        }
    }
}
