package co.com.base.api;

import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import co.com.base.api.dto.ApiResponse;
import reactor.core.publisher.Mono;

public abstract class BaseHandler {

    protected Mono<ServerResponse> handleSuccess(ServerRequest request, Object data) {
        ApiResponse<Object> response = new ApiResponse<>(true, request.path(),
                HttpStatus.OK.name(), HttpStatus.OK.value(), data, null);
        return ServerResponse
                .ok()
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .bodyValue(response);
    }

    protected Mono<ServerResponse> handleCreated(ServerRequest request, Object data) {
        ApiResponse<Object> response = new ApiResponse<>(true, request.path(),
                HttpStatus.CREATED.name(), HttpStatus.CREATED.value(), data, null);
        return ServerResponse
                .status(HttpStatus.CREATED)
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .bodyValue(response);
    }

    protected Mono<ServerResponse> handleNoContent(ServerRequest request) {
        ApiResponse<Object> response = new ApiResponse<>(true, request.path(),
                HttpStatus.OK.name(), HttpStatus.OK.value(), null, null);
        return ServerResponse
                .ok()
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .bodyValue(response);
    }

    protected Mono<ServerResponse> handleUnauthorized(ServerRequest request, String message) {
        return handleError(request, HttpStatus.UNAUTHORIZED, message);
    }

    protected Mono<ServerResponse> handleBadRequest(ServerRequest request, String message) {
        return handleError(request, HttpStatus.BAD_REQUEST, message);
    }

    protected Mono<ServerResponse> handleNotFound(ServerRequest request, String message) {
        return handleError(request, HttpStatus.NOT_FOUND, message);
    }

    protected Mono<ServerResponse> handleInternalError(ServerRequest request, Throwable error) {
        return handleError(request, HttpStatus.INTERNAL_SERVER_ERROR,
                error.getMessage() != null ? error.getMessage() : "Error interno del servidor");
    }

    private Mono<ServerResponse> handleError(ServerRequest request, HttpStatus status, String message) {
        ApiResponse<Object> response = new ApiResponse<>(false, request.path(),
                status.name(), status.value(), null, message);
        return ServerResponse
                .status(status)
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON))
                .bodyValue(response);
    }
}
