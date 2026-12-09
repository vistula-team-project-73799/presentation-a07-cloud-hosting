package com.vistula.taskmanager.dto;

/** Body of GET /api/info */
public record InfoResponse(String studentId, String applicationName, String version) {
}
