package com.vanguardtech.storepulse.platform.assets.infrastructure.persistence.jpa.repositories;

import com.vanguardtech.storepulse.platform.assets.domain.model.aggregates.DetectedIoTDevice;
import com.vanguardtech.storepulse.platform.assets.domain.model.valueobjects.DetectionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DetectedIoTDeviceRepository extends JpaRepository<DetectedIoTDevice, Long> {

    Optional<DetectedIoTDevice> findBySerialNumber(String serialNumber);

    List<DetectedIoTDevice> findByGalleryIdAndStatusOrderByLastDetectedAtDesc(Long galleryId, DetectionStatus status);
}
