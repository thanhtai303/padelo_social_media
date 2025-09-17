package com.example.padelo.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.padelo.entities.Country;
import com.example.padelo.entities.Hobby;
import com.example.padelo.entities.Race;
import com.example.padelo.entities.SkinColor;
import com.example.padelo.repositories.CountryRepository;
import com.example.padelo.repositories.HobbyRepository;
import com.example.padelo.repositories.RaceRepository;
import com.example.padelo.repositories.SkinColorRepository;

@Service
public class BehaviourService {

  @Autowired
  RaceRepository raceRepository;

  @Autowired
  CountryRepository countryRepository;

  @Autowired
  SkinColorRepository skinColorRepository;

  @Autowired
  HobbyRepository hobbyRepository;

  public List<Race> getAllRaces() {
    return raceRepository.findAll();
  }

  public List<Country> getAllCountries() {
    return countryRepository.findAll();
  }

  public List<SkinColor> getAllSkinColors() {
    return skinColorRepository.findAll();
  }

  public List<Hobby> getAllHobbies() {
    return hobbyRepository.findAll();
  }

}
