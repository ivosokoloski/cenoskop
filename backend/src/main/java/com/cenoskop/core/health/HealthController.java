package com.cenoskop.core.health;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Tells the frontend whether the backend and the database work. */
@RestController
class HealthController {

    private final DatabaseHealth databaseHealth;

    HealthController(DatabaseHealth databaseHealth) {
        this.databaseHealth = databaseHealth;
    }

    @GetMapping("/api/health")
    HealthResponse health() {
        databaseHealth.check();
        // We only get here if check() did not throw. Status 200 is the default.
        return new HealthResponse("OK", "OK");
    }

    /** Turns a database failure into a ProblemDetail (RFC 9457) with a stable "code". */
    @ExceptionHandler(DataAccessException.class)
    ProblemDetail databaseUnavailable() {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "The database does not answer.");
        // The frontend reads "code", never the text of "detail". We do not expose the exception message.
        problem.setProperty("code", "DATABASE_UNAVAILABLE");
        return problem;
    }
}
