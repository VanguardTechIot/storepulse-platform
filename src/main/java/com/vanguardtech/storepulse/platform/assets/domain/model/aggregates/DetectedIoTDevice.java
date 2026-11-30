package com.vanguardtech.storepulse.platform.assets.domain.model.aggregates;

import com.vanguardtech.storepulse.platform.assets.domain.exceptions.AssetsError;
import com.vanguardtech.storepulse.platform.assets.domain.model.valueobjects.DetectionStatus;
import com.vanguardtech.storepulse.platform.assets.domain.model.valueobjects.IoTDeviceType;
import com.vanguardtech.storepulse.platform.shared.domain.exceptions.BusinessRuleException;
import com.vanguardtech.storepulse.platform.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Node that an edge gateway of the gallery detected and that is not an IoT device yet
 * (Aggregate Root). The administrator registers it in a resource or rejects it.
 */
@Entity
@Table(name = "detected_iot_devices")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DetectedIoTDevice extends AuditableAbstractAggregateRoot<DetectedIoTDevice> {

    @Column(nullable = false, unique = true)
    private String serialNumber;

    /** Function of the node; empty until the administrator chooses it, unless the node reports it. */
    @Enumerated(EnumType.STRING)
    private IoTDeviceType type;

    @Column(nullable = false)
    private Long galleryId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DetectionStatus status;

    @Column(nullable = false)
    private Instant lastDetectedAt;

    /**
     * @param serialNumber identifier the node reports, stored in upper case like the IoT devices
     * @param type         function of the node, or {@code null} when the node does not report it
     * @param galleryId    gallery of the edge gateway that detected it
     * @param detectedAt   moment of the detection
     */
    public DetectedIoTDevice(String serialNumber, IoTDeviceType type, Long galleryId, Instant detectedAt) {
        if (serialNumber == null || serialNumber.isBlank()) throw new IllegalArgumentException("Serial number is required");
        if (galleryId == null || galleryId <= 0) throw new IllegalArgumentException("Gallery id must be a positive number");
        this.serialNumber = serialNumber.trim().toUpperCase();
        this.type = type;
        this.galleryId = galleryId;
        this.status = DetectionStatus.PENDING;
        this.lastDetectedAt = detectedAt;
    }

    public boolean isPending() {
        return status == DetectionStatus.PENDING;
    }

    /**
     * Records that the node was detected again; a pending node takes the type it reports. A node
     * registered before is only detected again when its device was removed, so it waits again for
     * the administrator of the gallery that detects it now.
     */
    public void detectAgain(IoTDeviceType type, Long galleryId, Instant detectedAt) {
        if (status == DetectionStatus.REGISTERED) {
            this.status = DetectionStatus.PENDING;
            this.galleryId = galleryId;
        }
        if (isPending() && type != null) this.type = type;
        this.lastDetectedAt = detectedAt;
    }

    /**
     * @param type function the administrator chose, or {@code null} to keep the one the node reported
     * @return the type the node is registered with
     */
    public IoTDeviceType markRegistered(IoTDeviceType type) {
        requirePending();
        if (type != null) this.type = type;
        if (this.type == null) throw new IllegalArgumentException("Device type is required");
        this.status = DetectionStatus.REGISTERED;
        return this.type;
    }

    public void reject() {
        requirePending();
        this.status = DetectionStatus.REJECTED;
    }

    private void requirePending() {
        if (!isPending()) throw new BusinessRuleException(AssetsError.DETECTED_IOT_DEVICE_ALREADY_HANDLED);
    }
}
