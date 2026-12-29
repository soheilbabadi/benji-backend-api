package social.benji.benji_backend_api.config;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.time.Instant;
import java.util.Map;

/**
 * Liveness probe. Declared public in {@code SecurityConfig} so a load balancer or
 * uptime check can reach it without credentials; the response carries no
 * application state, only that the service is up and serving.
 */
@Tag(name = "Health", description = "Unauthenticated liveness probe for load balancers and uptime checks.")
@RestController
@RequestMapping("/api/health")
public class HealthController {

    @Operation(summary = "Report service liveness", description = "Always returns 200 while the application is serving requests.")
    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "timestamp", Instant.now().toString()));
    }
}