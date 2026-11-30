package com.vanguardtech.storepulse.platform.assets.domain.model.valueobjects;

/** Decision of the administrator about a node that an edge gateway detected. */
public enum DetectionStatus {
    /** Waiting for the administrator to register it in a resource or reject it. */
    PENDING,
    /** Registered as an IoT device of a resource. */
    REGISTERED,
    /** Rejected; the edge gateway keeps ignoring it. */
    REJECTED
}
