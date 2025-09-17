package com.example.padelo.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.padelo.dtos.ResponseObject;
import com.example.padelo.services.BehaviourService;

@RestController
@RequestMapping("/data/behaviors")
public class BehaviorController {

  @Autowired
  private BehaviourService behaviorService;

  @GetMapping("/countries")
  public ResponseEntity<ResponseObject> getCountries() {
    return ResponseEntity.ok(
        new ResponseObject("success", "200", null, "Countries retrieved successfully",
            behaviorService.getAllCountries()));
  }

  @GetMapping("/races")
  public ResponseEntity<ResponseObject> getRaces() {
    return ResponseEntity.ok(
        new ResponseObject("success", "200", null, "Races retrieved successfully", behaviorService.getAllRaces()));
  }

  @GetMapping("/skin-colors")
  public ResponseEntity<ResponseObject> getSkinColors() {
    return ResponseEntity.ok(
        new ResponseObject("success", "200", null, "Skin colors retrieved successfully",
            behaviorService.getAllSkinColors()));
  }

  @GetMapping("/hobbies")
  public ResponseEntity<ResponseObject> getHobbies() {
    return ResponseEntity.ok(
        new ResponseObject("success", "200", null, "Hobbies retrieved successfully", behaviorService.getAllHobbies()));
  }
}
