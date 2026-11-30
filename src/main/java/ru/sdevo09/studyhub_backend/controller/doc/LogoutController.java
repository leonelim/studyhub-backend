package ru.sdevo09.studyhub_backend.controller.doc;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Authentication")
public class LogoutController {
    /**
     * This endpoint is handled by Spring Security's LogoutFilter.
     * This empty method exists only for generating Swagger documentation.
     */
    @Operation(summary = "Logout", description = "Logout")
    @PostMapping("/logout")
    @SecurityRequirements
    void logout() {}
}
