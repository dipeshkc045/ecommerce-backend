package com.codesphere.event.common.user;

import com.codesphere.event.common.DomainEvent;

public record UserUpdatedEvent(
    String eventId,
    String userId,
    String email,
    String username
) implements DomainEvent {}
