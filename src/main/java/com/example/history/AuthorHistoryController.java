package com.example.history;

import java.net.SocketTimeoutException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
class AuthorHistoryController {
    private final AuthorHistoryService service;

    AuthorHistoryController(AuthorHistoryService service) {
        this.service = service;
    }

    @GetMapping("/api/authors/history")
    public List<String> history(@RequestParam("author") String author) {
        if(author.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Author is required");
        }
        return service.getAuthorHistory(author.strip());
    }

    @ExceptionHandler({RestClientException.class, InvalidPayloadException.class})
    public ResponseEntity<Void> upstreamError(Exception error) {
        error.printStackTrace();
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof SocketTimeoutException) {
                return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).build();
            }
        }
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();
    }
}