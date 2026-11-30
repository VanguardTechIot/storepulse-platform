package com.vanguardtech.storepulse.platform.iam.infrastructure.persistence.jpa.repositories;

import com.vanguardtech.storepulse.platform.iam.domain.model.aggregates.EdgeGateway;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Persistence of {@link EdgeGateway}. Keys are looked up by their hash. */
@Repository
public interface EdgeGatewayRepository extends JpaRepository<EdgeGateway, Long> {

    Optional<EdgeGateway> findByApiKeyHash(String apiKeyHash);
}
