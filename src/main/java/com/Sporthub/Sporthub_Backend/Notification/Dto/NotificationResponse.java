package com.Sporthub.Sporthub_Backend.Notification.Dto;

import java.time.LocalDateTime;

import lombok.Builder;

@Builder
public record NotificationResponse(

        String id,

        String type,

        String titre,

        String message,

        String sourceType,

        Long sourceId,

        String statut,

        LocalDateTime dateCreation,

        Boolean lu
) {
}
