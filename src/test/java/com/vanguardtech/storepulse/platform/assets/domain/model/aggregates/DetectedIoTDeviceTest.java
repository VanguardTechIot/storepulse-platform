package com.vanguardtech.storepulse.platform.assets.domain.model.aggregates;

import com.vanguardtech.storepulse.platform.assets.domain.model.valueobjects.DetectionStatus;
import com.vanguardtech.storepulse.platform.assets.domain.model.valueobjects.IoTDeviceType;
import com.vanguardtech.storepulse.platform.shared.domain.exceptions.BusinessRuleException;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class DetectedIoTDeviceTest {

    @Test
    void aDetectedNodeWaitsForTheAdministratorWithItsSerialNumberInUpperCase() {
        var detection = new DetectedIoTDevice(" sp-smk-b09 ", IoTDeviceType.SMOKE_NODE, 1L, Instant.now());

        assertEquals("SP-SMK-B09", detection.getSerialNumber());
        assertEquals(DetectionStatus.PENDING, detection.getStatus());
    }

    @Test
    void aNodeThatDoesNotReportItsTypeTakesItWhenItReportsItLater() {
        var detection = new DetectedIoTDevice("SP-CON-C07", null, 1L, Instant.now());

        detection.detectAgain(IoTDeviceType.CONSUMPTION_NODE, 1L, Instant.now());

        assertEquals(IoTDeviceType.CONSUMPTION_NODE, detection.getType());
    }

    @Test
    void aNodeWhoseDeviceWasRemovedWaitsAgainForTheAdministrator() {
        var detection = new DetectedIoTDevice("SP-SMK-B09", IoTDeviceType.SMOKE_NODE, 1L, Instant.now());
        detection.markRegistered(null);

        detection.detectAgain(null, 1L, Instant.now());

        assertTrue(detection.isPending());
        assertEquals(IoTDeviceType.SMOKE_NODE, detection.getType());
    }

    @Test
    void aRegisteredNodeCannotBeRejected() {
        var detection = new DetectedIoTDevice("SP-SMK-B09", IoTDeviceType.SMOKE_NODE, 1L, Instant.now());
        detection.markRegistered(null);

        var exception = assertThrows(BusinessRuleException.class, detection::reject);
        assertEquals("detected_iot_device_already_handled", exception.getMessage());
    }

    @Test
    void aRejectedNodeKeepsItsDecisionWhenItIsDetectedAgain() {
        var detection = new DetectedIoTDevice("SP-INT-C04", IoTDeviceType.INTRUSION_NODE, 1L, Instant.now());
        detection.reject();
        var later = Instant.now().plusSeconds(60);

        detection.detectAgain(IoTDeviceType.SMOKE_NODE, 1L, later);

        assertEquals(DetectionStatus.REJECTED, detection.getStatus());
        assertEquals(IoTDeviceType.INTRUSION_NODE, detection.getType());
        assertEquals(later, detection.getLastDetectedAt());
    }
}
