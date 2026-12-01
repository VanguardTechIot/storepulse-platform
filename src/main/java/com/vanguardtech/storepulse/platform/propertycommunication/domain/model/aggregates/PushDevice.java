package com.vanguardtech.storepulse.platform.propertycommunication.domain.model.aggregates;

import com.vanguardtech.storepulse.platform.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "push_devices")
@Getter
public class PushDevice extends AuditableAbstractAggregateRoot<PushDevice> {

    public static final int TOKEN_MAX_LENGTH = 512;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, unique = true, length = TOKEN_MAX_LENGTH)
    private String token;

    protected PushDevice() {
    }

    public PushDevice(Long userId, String token) {
        if (token == null || token.isBlank() || token.trim().length() > TOKEN_MAX_LENGTH)
            throw new IllegalArgumentException("Push device token must have between 1 and 512 characters");
        this.token = token.trim();
        assignTo(userId);
    }

    public void assignTo(Long userId) {
        if (userId == null || userId <= 0)
            throw new IllegalArgumentException("User id must be a positive number");
        this.userId = userId;
    }

    public boolean belongsTo(Long userId) {
        return this.userId.equals(userId);
    }
}
