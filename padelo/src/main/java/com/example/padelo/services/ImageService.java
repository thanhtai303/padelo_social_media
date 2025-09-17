package com.example.padelo.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.padelo.entities.Image;
import com.example.padelo.enums.ImageTypeEnum;
import com.example.padelo.repositories.ImageRepository;
import com.example.padelo.repositories.UserRepository;

@Service
public class ImageService {

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private UserRepository userRepository;

    public Image getImageUrlByFieldAndUserId() {
        var context = SecurityContextHolder.getContext();
        var userMail = context.getAuthentication().getName();
        var user = userRepository.findByEmail(userMail);

        var data = imageRepository.findByFieldAndUserId(ImageTypeEnum.SECRET_BIO.toString(), user.getId());
        if (data.isPresent()) {
            var returnData = data.get();
            returnData.setUrlList(data.get().getUrlList());
            return returnData;
        } else {
            throw new RuntimeException("Image not found for field: " + ImageTypeEnum.SECRET_BIO.toString()
                    + " and userId: " + user.getId());
        }
    }
}
