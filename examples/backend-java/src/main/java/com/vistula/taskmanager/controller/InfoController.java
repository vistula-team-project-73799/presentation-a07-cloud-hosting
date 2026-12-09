package com.vistula.taskmanager.controller;

import com.vistula.taskmanager.dto.InfoResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** GET /api/info - public, no authentication. Values come from application.properties. */
@RestController
public class InfoController {

    private final String studentId;
    private final String applicationName;
    private final String version;

    public InfoController(@Value("${app.info.student-id}") String studentId,
                          @Value("${app.info.application-name}") String applicationName,
                          @Value("${app.info.version}") String version) {
        this.studentId = studentId;
        this.applicationName = applicationName;
        this.version = version;
    }

    @GetMapping("/api/info")
    public InfoResponse info() {
        return new InfoResponse(studentId, applicationName, version);
    }
}
