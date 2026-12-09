package br.com.fiap.gatewayapi.infra.handler;

import br.com.fiap.gatewayapi.infra.handler.dto.ErrorResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Order(-2)
@Component
@RequiredArgsConstructor
public class GlobalExceptionHandler implements WebExceptionHandler {

    private final JsonMapper jsonMapper;

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        var response = exchange.getResponse();

        if (response.isCommitted()) {
            return Mono.error(ex);
        }

        var erro = switch (ex) {
            case ResponseStatusException responseStatusException -> handleResponseStatusException(responseStatusException, exchange.getRequest());
            default -> handleException(ex, exchange.getRequest());
        };

        response.setStatusCode(HttpStatusCode.valueOf(erro.status()));
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        return response.writeWith(Mono.just(response.bufferFactory().wrap(jsonMapper.writeValueAsBytes(erro))));
    }

    private ErrorResponseDTO handleResponseStatusException(ResponseStatusException ex, ServerHttpRequest pServerHttpRequest) {

        if (ex.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
            return new ErrorResponseDTO(
                    HttpStatus.NOT_FOUND.value(),
                    "Recurso Não Encontrado!",
                    pServerHttpRequest.getPath().value(),
                    "/GatewayAPI/problems/recurso-nao-encontrado",
                    "O endpoint informado não existe!");
        }

        return new ErrorResponseDTO(
                ex.getStatusCode().value(),
                "Requisição Inválida!",
                pServerHttpRequest.getPath().value(),
                "/GatewayAPI/problems/requisicao-invalida",
                "A requisição não pôde ser atendida!",
                ex.getReason());
    }

    private ErrorResponseDTO handleException(Throwable ex, ServerHttpRequest pServerHttpRequest) {

        log.error("Erro inesperado em {}", pServerHttpRequest.getPath().value(), ex);

        return new ErrorResponseDTO(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Erro Interno no Servidor!",
                pServerHttpRequest.getPath().value(),
                "/GatewayAPI/problems/erro-interno",
                "Ocorreu um erro inesperado. Tente novamente mais tarde!");
    }
}