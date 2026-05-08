package com.pool.gateway.controller;

import org.springframework.http.HttpStatusCode;

public class GatewayException extends RuntimeException {
    private final HttpStatusCode status;
    private final String responseBody;

    public GatewayException(HttpStatusCode status, String responseBody) {
        this.status = status;
        this.responseBody = responseBody;
    }

    public HttpStatusCode getStatus() {
        return status;
    }

    public String getResponseBody() {
        return responseBody;
    }
}
