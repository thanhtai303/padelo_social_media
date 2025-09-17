package com.example.padelo.controllers;

import com.example.padelo.services.KafkaConnectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/kafka")
public class KafkaController {

    @Autowired
    private KafkaConnectionService kafkaConnectionService;

    @GetMapping("/check-connection")
    public ResponseEntity<String> checkKafkaConnection() {
        boolean isConnected = kafkaConnectionService.isKafkaConnected();
        return ResponseEntity.ok("Kafka connection: " + (isConnected ? "OK" : "FAILED"));
    }
}