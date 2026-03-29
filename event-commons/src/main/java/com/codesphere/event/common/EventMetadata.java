package com.codesphere.event.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventMetadata {
    private String eventId;
    private String eventType;
    private String source;
    private LocalDateTime timestamp;

    public static EventMetadata create(String eventId, String source, String eventType) {
        return EventMetadata.builder()
                .eventId(eventId)
                .source(source)
                .eventType(eventType)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
