package com.vanguardtech.storepulse.platform.iam.infrastructure.authorization;

import com.vanguardtech.storepulse.platform.iam.domain.model.aggregates.EdgeGateway;

/**
 * Edge gateway authenticated in the current request, as stored in the Spring Security context.
 *
 * @param edgeGatewayId identifier of the gateway
 * @param galleryId     gallery where it is installed
 */
public record EdgeGatewayPrincipal(Long edgeGatewayId, Long galleryId) {

    public static final String ROLE = "EDGE_GATEWAY";

    public static EdgeGatewayPrincipal from(EdgeGateway edgeGateway) {
        return new EdgeGatewayPrincipal(edgeGateway.getId(), edgeGateway.getGalleryId());
    }

    /** @return the Spring Security authority {@code ROLE_EDGE_GATEWAY} */
    public String authority() {
        return "ROLE_" + ROLE;
    }
}
