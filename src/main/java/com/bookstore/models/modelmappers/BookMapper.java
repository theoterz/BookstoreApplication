package com.bookstore.models.modelmappers;

import com.bookstore.models.dtos.BookDTO;
import com.bookstore.models.dtos.BookViewDTO;
import com.bookstore.models.entities.Book;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface BookMapper {

    @Mapping(source = "genre.name", target = "genreName")
    BookViewDTO bookToBookViewDTO(Book book);

    Book bookDTOToBook(BookDTO bookDTO);

    @Mapping(source = "genre.genreId", target = "genreId")
    BookDTO bookToBookDTO(Book book);
}
