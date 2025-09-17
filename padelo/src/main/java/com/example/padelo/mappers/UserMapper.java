package com.example.padelo.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.padelo.dtos.GetListFriendsDTO;
import com.example.padelo.dtos.UserRegister;
import com.example.padelo.entities.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "enabled", ignore = true)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "role", ignore = true)
  @Mapping(target = "behavior", ignore = true)
  @Mapping(target = "searchTerm", ignore = true)
  @Mapping(target = "lastSeen", ignore = true)
  @Mapping(target = "online", ignore = true)
  @Mapping(target = "hobbies", ignore = true)
  @Mapping(target = "hobbiesList", ignore = true)
  User toUser(UserRegister newUser);

  @Mapping(target = "chatRoom", ignore = true)
  GetListFriendsDTO toGetListFriendsDTO(User user);
}
