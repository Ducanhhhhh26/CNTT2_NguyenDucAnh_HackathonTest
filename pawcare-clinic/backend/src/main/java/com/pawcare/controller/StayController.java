package com.pawcare.controller;

import com.pawcare.*;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.*;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestController
public class StayController {
    private final StayService service;
    public StayController(StayService service) { this.service = service; }

    @GetMapping("/api/stays")
    public List<Stay> list(@RequestParam(defaultValue = "") String petName,
                           @RequestParam(required = false) String status) {
        return service.list(petName, status);
    }

    @PostMapping("/api/stays")
    @ResponseStatus(HttpStatus.CREATED)
    public Stay create(@RequestBody JsonNode body) { return service.create(body); }

    @PatchMapping("/api/stays/{id}/cancel")
    public Stay cancel(@PathVariable long id) { return service.cancel(id); }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<?> error(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("error", e.getReason()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    Map<String, String> malformed() { return Map.of("error", "Dữ liệu không hợp lệ"); }

    @PatchMapping("/api/stays/{id}/reschedule")
    public StayService.Change change(@PathVariable long id, @RequestBody JsonNode body) {
        return service.change(id, body.path("newDate").asText(""));
    }

    @GetMapping("/api/stays/{id}/history")
    public List<RescheduleLog> history(@PathVariable long id) {
        return service.history(id);
    }

    @PatchMapping("/api/stays/{id}/complete")
    public Stay complete(@PathVariable long id, @RequestBody(required=false) JsonNode body) {
        return service.complete(id, body);
    }

    @GetMapping("/api/reports/daily")
    public StayService.Report report(@RequestParam(defaultValue="") String date) {
        return service.report(date);
    }
}
