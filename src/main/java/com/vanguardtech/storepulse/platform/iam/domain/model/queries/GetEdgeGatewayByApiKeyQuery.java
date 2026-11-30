package com.vanguardtech.storepulse.platform.iam.domain.model.queries;

/**
 * Looks up the edge gateway that owns a key.
 *
 * @param apiKey plain key received in the {@code X-Edge-Key} header
 */
public record GetEdgeGatewayByApiKeyQuery(String apiKey) {
}
