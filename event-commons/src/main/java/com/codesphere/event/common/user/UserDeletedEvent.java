package com.codesphere.event.common.user;

import com.codesphere.event.common.DomainEvent;

public record UserDeletedEvent(
    String eventId,
    String userId
) implements DomainEvent {}
