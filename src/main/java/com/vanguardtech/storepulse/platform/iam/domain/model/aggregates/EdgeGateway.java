package com.vanguardtech.storepulse.platform.iam.domain.model.aggregates;

import com.vanguardtech.storepulse.platform.iam.domain.model.valueobjects.EdgeApiKey;
import com.vanguardtech.storepulse.platform.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Edge gateway installed in a commercial gallery (Aggregate Root). It authenticates with its own
 * API key, which never expires, instead of the access token of a user.
 */
@Entity
@Table(name = "edge_gateways")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EdgeGateway extends AuditableAbstractAggregateRoot<EdgeGateway> {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Long galleryId;

    @Column(nullable = false, unique = true, length = 64)
    private String apiKeyHash;

    /**
     * @param name      name of the gateway, for example the place where it is installed
     * @param galleryId gallery where the gateway is installed
     * @param apiKey    key the gateway sends in the {@code X-Edge-Key} header
     */
    public EdgeGateway(String name, Long galleryId, EdgeApiKey apiKey) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Edge gateway name is required");
        if (galleryId == null || galleryId <= 0) throw new IllegalArgumentException("Gallery id must be a positive number");
        if (apiKey == null) throw new IllegalArgumentException("Edge API key is required");
        this.name = name.trim();
        this.galleryId = galleryId;
        this.apiKeyHash = apiKey.hash();
    }
}
