package com.example.repairserviceapi.controllers;

import com.example.repairserviceapi.model.RepairCreateRequest;
import com.example.repairserviceapi.model.RepairRequest;
import com.example.repairserviceapi.service.RepairService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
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
}
