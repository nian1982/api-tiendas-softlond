package co.com.base.api;

import java.util.Map;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import reactor.core.publisher.Mono;

@Component
public class AuthHandler extends BaseHandler {

    public Mono<ServerResponse> me(ServerRequest request) {
        return request.principal()
                .flatMap(principal -> {
                    if (principal instanceof UsernamePasswordAuthenticationToken auth) {
                        var data = Map.of(
                                "username", auth.getName(),
                                "roles", auth.getAuthorities().stream()
                                        .map(GrantedAuthority::getAuthority)
                                        .toList()
                        );
                        return handleSuccess(request, data);
                    }
                    return handleUnauthorized(request, "Not authenticated");
                });
    }
}
