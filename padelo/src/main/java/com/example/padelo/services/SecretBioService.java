package com.example.padelo.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.padelo.dtos.CreateSecretBioDto;
import com.example.padelo.dtos.GetListMatchSecretBio;
import com.example.padelo.entities.SecretBio;
import com.example.padelo.repositories.SecretBioRepository;
import com.example.padelo.repositories.SecretMessageRepository;
import com.example.padelo.repositories.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.transaction.Transactional;

@Service
public class SecretBioService {
    @Autowired
    private SecretBioRepository secretBioRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SecretMessageRepository secretMessageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MatchSecretBioService matchSecretBioService;

    @SuppressWarnings("deprecation")
    public SecretBio createSecretBio(CreateSecretBioDto createSecretBioDto) {

        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var user = userRepository.findByEmail(userMail);
        if (secretBioRepository.findByUserId(user.getId()).isPresent()) {
            throw new RuntimeException("User already has a secret bio");
        }
        var secretBio = new SecretBio();
        secretBio.setUserId(user.getId());
        secretBio.setNickName(createSecretBioDto.getNickName());
        secretBio.setAiAvatar(createSecretBioDto.getAiAvatar());
        secretBio.setAboutMe(createSecretBioDto.getAboutMe());
        secretBio.setSkinColor(createSecretBioDto.getSkinColor());
        secretBio.setTattoo(createSecretBioDto.getTatoo());
        secretBio.setZodiac(calculateZodiac(user.getDateOfBirth()));

        secretBio.setUser(user);
        secretBio.setCountry(user.getCountry());
        secretBio.setRace(user.getRace());
        secretBio.setGender(user.getGender());
        secretBio.setHobbies(user.getHobbies());
        secretBio.setHobbiesList(user.getHobbiesList());

        if (user.getDateOfBirth() != null) {
            int birthYear = user.getDateOfBirth().getYear();
            secretBio.setAge(LocalDateTime.now().getYear() - birthYear - 1900);
        } else {
            secretBio.setAge(0);
        }

        return secretBioRepository.save(secretBio);

    }

    public List<SecretBio> findMatchingSecretBios() {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var user = userRepository.findByEmail(userMail);
        Optional<SecretBio> currentUserBio = secretBioRepository.findByUserId(user.getId());

        if (currentUserBio.isEmpty()) {
            throw new RuntimeException("User does not have a secret bio");
        }

        SecretBio currentBio = currentUserBio.get();

        var data = secretBioRepository.findAllMatchingSecretBios(
                currentBio.getUserId(),
                currentBio.getCountry(),
                currentBio.getGender(),
                this.convertHobbiesToJson(currentBio.getHobbiesList()),
                currentBio.getAge(),
                currentBio.getRace(),
                currentBio.getSkinColor(),
                currentBio.getZodiac(),
                currentBio.getTattoo());

        var matched = matchSecretBioService.getMatches();
        var sentOrReceived = matchSecretBioService.findSentOrReceivedMatchRequests();

        for (int i = 0; i < data.size(); i++) {
            for (GetListMatchSecretBio match : matched) {
                if (data.get(i).getId() == match.getId()) {
                    data.remove(i);
                }
            }
            if (data.get(i).getId() == currentBio.getId()) {
                data.remove(i);
            }
            for (SecretBio match : sentOrReceived) {
                if (data.get(i).getId() == match.getId()) {
                    data.remove(i);
                }
            }
        }
        return data;
    }

    private String convertHobbiesToJson(List<String> hobbies) {
        try {
            if (hobbies == null || hobbies.isEmpty()) {
                return "[]";
            }
            return objectMapper.writeValueAsString(hobbies);
        } catch (Exception e) {
            throw new RuntimeException("Error converting hobbies to JSON", e);
        }
    }

    public SecretBio getSecretBioByUserId(int userId) {
        var data = secretBioRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Secret bio not found for user ID: " + userId));
        data.setHobbiesList(data.getHobbiesList());
        return data;

    }

    public SecretBio getCurrentUserSecretBio() {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var user = userRepository.findByEmail(userMail);
        Optional<SecretBio> secretBioOptional = secretBioRepository.findByUserId(user.getId());
        if (secretBioOptional.isEmpty()) {
            return null;
        }
        SecretBio secretBio = secretBioOptional.get();
        secretBio.setHobbiesList(secretBio.getHobbiesList());
        return secretBio;

    }

    public SecretBio updateSecretBio(CreateSecretBioDto createSecretBioDto) {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var user = userRepository.findByEmail(userMail);
        int userId = user.getId();
        SecretBio secretBio = secretBioRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Secret bio not found for user ID: " + userId));

        secretBio.setNickName(createSecretBioDto.getNickName());
        secretBio.setAiAvatar(createSecretBioDto.getAiAvatar());
        secretBio.setAboutMe(createSecretBioDto.getAboutMe());
        secretBio.setSkinColor(createSecretBioDto.getSkinColor());
        secretBio.setTattoo(createSecretBioDto.getTatoo());

        return secretBioRepository.save(secretBio);
    }

    public static String calculateZodiac(Date birthday) {
        if (birthday == null) {
            throw new IllegalArgumentException("Birthday cannot be null");
        }

        LocalDate localDate = birthday.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        int month = localDate.getMonthValue();
        int day = localDate.getDayOfMonth();

        if ((month == 3 && day >= 21) || (month == 4 && day <= 19)) {
            return "Aries";
        } else if ((month == 4 && day >= 20) || (month == 5 && day <= 20)) {
            return "Taurus";
        } else if ((month == 5 && day >= 21) || (month == 6 && day <= 20)) {
            return "Gemini";
        } else if ((month == 6 && day >= 21) || (month == 7 && day <= 22)) {
            return "Cancer";
        } else if ((month == 7 && day >= 23) || (month == 8 && day <= 22)) {
            return "Leo";
        } else if ((month == 8 && day >= 23) || (month == 9 && day <= 22)) {
            return "Virgo";
        } else if ((month == 9 && day >= 23) || (month == 10 && day <= 22)) {
            return "Libra";
        } else if ((month == 10 && day >= 23) || (month == 11 && day <= 21)) {
            return "Scorpio";
        } else if ((month == 11 && day >= 22) || (month == 12 && day <= 21)) {
            return "Sagittarius";
        } else if ((month == 12 && day >= 22) || (month == 1 && day <= 19)) {
            return "Capricorn";
        } else if ((month == 1 && day >= 20) || (month == 2 && day <= 18)) {
            return "Aquarius";
        } else if ((month == 2 && day >= 19) || (month == 3 && day <= 20)) {
            return "Pisces";
        }

        return "Unknown";
    }

    @Scheduled(fixedRate = 60 * 60 * 1000)
    @Transactional
    public void deleteExpiredMessages() {
        LocalDateTime threshold = LocalDateTime.now().minusHours(24);
        secretMessageRepository.deleteBySentAtBefore(threshold);

    }

}
