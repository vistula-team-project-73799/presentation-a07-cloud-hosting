package com.vistula.taskmanager.dto;

import java.time.Instant;
import java.util.Map;

/**
 * Same JSON shape for every error, e.g.
 * {"timestamp":"...","status":404,"error":"Not Found","message":"Task 99 not found","path":"/api/tasks/99","fieldErrors":{}}
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
}
