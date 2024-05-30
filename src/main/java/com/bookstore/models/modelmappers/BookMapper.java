package com.bookstore.models.modelmappers;

import com.bookstore.models.dtos.requestdtos.BookRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.entities.Book;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface BookMapper {

    @Mapping(source = "genre.name", target = "genreName")
    BookResponseDTO bookToBookResponseDTO(Book book);

    Book bookRequestDTOToBook(BookRequestDTO bookDTO);

    @Mapping(source = "genre.genreId", target = "genreId")
    BookRequestDTO bookToBookRequestDTO(Book book);
}
