package com.bookstore.models.modelmappers;

import com.bookstore.models.dtos.requestdtos.UserRequestDTO;
import com.bookstore.models.dtos.responsedtos.UserResponseDTO;
import com.bookstore.models.entities.User;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    injectionStrategy = InjectionStrategy.CONSTRUCTOR,
    uses = BookMapper.class)
public interface UserMapper {

  UserResponseDTO userToUserResponseDTO(User user);

  User userRequestDTOToUser(UserRequestDTO userDTO);

  UserRequestDTO userToUserRequestDTO(User user);
}
