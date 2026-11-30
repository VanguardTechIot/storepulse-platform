package com.vanguardtech.storepulse.platform.iam.infrastructure.authorization;

import com.vanguardtech.storepulse.platform.iam.domain.model.queries.GetEdgeGatewayByApiKeyQuery;
import com.vanguardtech.storepulse.platform.iam.domain.services.EdgeGatewayQueryService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Authenticates an edge gateway from its {@code X-Edge-Key} header. Requests without a known key
 * continue unauthenticated and the security rules decide whether they may proceed.
 *
 * <p>It is not a Spring bean on purpose, like {@link JwtAuthorizationFilter}.
 */
@RequiredArgsConstructor
public class EdgeGatewayAuthorizationFilter extends OncePerRequestFilter {

    public static final String EDGE_KEY_HEADER = "X-Edge-Key";

    private final EdgeGatewayQueryService edgeGatewayQueryService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        var apiKey = request.getHeader(EDGE_KEY_HEADER);
        if (apiKey != null && !apiKey.isBlank() && SecurityContextHolder.getContext().getAuthentication() == null) {
            edgeGatewayQueryService.handle(new GetEdgeGatewayByApiKeyQuery(apiKey))
                    .map(EdgeGatewayPrincipal::from)
                    .ifPresent(principal -> authenticate(principal, request));
        }
        filterChain.doFilter(request, response);
    }

    private void authenticate(EdgeGatewayPrincipal principal, HttpServletRequest request) {
        var authentication = new UsernamePasswordAuthenticationToken(principal, null,
                List.of(new SimpleGrantedAuthority(principal.authority())));
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
