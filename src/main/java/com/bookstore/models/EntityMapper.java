package com.bookstore.models;

import com.bookstore.models.dtos.BookDTO;
import com.bookstore.models.dtos.BookViewDTO;
import com.bookstore.models.dtos.UserDTO;
import com.bookstore.models.dtos.UserViewDTO;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EntityMapper{

    EntityMapper INSTANCE = Mappers.getMapper(EntityMapper.class);

    @Mapping(source = "genre.name", target = "genreName")
    BookViewDTO bookToBookViewDTO(Book book);

    Book bookDTOToBook(BookDTO bookDTO);

    @Mapping(source = "genre.name", target = "genreName")
    BookDTO bookToBookDTO(Book book);


    UserViewDTO userToUserViewDTO(User user);
    User userDTOToUser(UserDTO userDTO);
    UserDTO userToUserDTO(User user);
}
