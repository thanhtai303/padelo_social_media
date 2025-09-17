package com.example.padelo.dtos;

import java.util.List;

import lombok.Data;

@Data
public class GetFriendsAndMatchedSecretBioDTO {
    List<GetListFriendsDTO> friends;
    List<GetListMatchSecretBio> matchedSecretBios;
}
