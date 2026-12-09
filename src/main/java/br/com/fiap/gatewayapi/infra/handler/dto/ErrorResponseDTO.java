package br.com.fiap.gatewayapi.infra.handler.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.net.URI;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponseDTO(

        int status,

        String title,

        String instance,

        URI type,

        String detail,

        Object errors,

        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy - HH:mm:ss")
        LocalDateTime timestamp

) {
    public ErrorResponseDTO(int status, String title, String instance, String type, String detail, Object errors) {
        this(status, title, instance, URI.create(type), detail, errors, LocalDateTime.now());
    }

    public ErrorResponseDTO(int status, String title, String instance, String type, String detail) {
        this(status, title, instance, URI.create(type), detail, null, LocalDateTime.now());
    }
}