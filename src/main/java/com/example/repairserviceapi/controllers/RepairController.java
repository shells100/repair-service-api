package com.example.repairserviceapi.controllers;

import com.example.repairserviceapi.model.RepairCreateRequest;
import com.example.repairserviceapi.model.RepairRequest;
import com.example.repairserviceapi.model.RepairResult;
import com.example.repairserviceapi.model.RepairResultRequest;
import com.example.repairserviceapi.service.RepairService;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class RepairController {
    private final RepairService service;

    public RepairController(RepairService service) {
        this.service = service;
    }

    @PostMapping("/requests")
    public ResponseEntity<RepairRequest> postRequests(@RequestBody RepairCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createRequest(req));
    }

    @GetMapping("/requests")
    public ResponseEntity<Iterable<RepairRequest>> getRequests() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(service.getAllRequests());
    }

    @GetMapping("/requests/{id}")
    public ResponseEntity<RepairRequest> getRequestsId(@PathVariable long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(service.getRequestById(id));
    }

    @GetMapping(path = "/requests", params = "email")
    public ResponseEntity<List<RepairRequest>> getRequestsEmail(@RequestParam String email) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(service.getRequestsByEmail(email));
    }

    @GetMapping("/requests/active")
    public ResponseEntity<List<RepairRequest>> getActiveRequests() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(service.getActiveRequests());
    }

    @PatchMapping("/requests/{id}/start")
    public ResponseEntity<Void> patchRequestStart(@PathVariable long id) {
        service.moveRequestToProgress(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PostMapping("/requests/{id}/complete")
    public ResponseEntity<RepairResult> postRequestComplete(@PathVariable long id,
                                                            @RequestBody RepairResultRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.moveRequestToCompleted(id, req));
    }

    @GetMapping("/requests/{id}/result")
    public ResponseEntity<RepairResult> getRequestsResultId(@PathVariable long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(service.getRepairResultById(id));
    }
}
