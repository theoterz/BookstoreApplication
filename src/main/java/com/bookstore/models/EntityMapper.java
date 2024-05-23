package com.bookstore.models;

import com.bookstore.models.dtos.BookDTO;
import com.bookstore.models.dtos.BookViewDTO;
import com.bookstore.models.entities.Book;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface EntityMapper {

    EntityMapper INSTANCE = Mappers.getMapper(EntityMapper.class);

    BookViewDTO bookToBookViewDTO(Book book);
    Book bookDTOToBook(BookDTO bookDTO);
    BookDTO bookToBookDTO(Book book);
}
