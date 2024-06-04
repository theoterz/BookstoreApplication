package com.bookstore.models.modelmappers;

import com.bookstore.models.dtos.requestdtos.GenreRequestDTO;
import com.bookstore.models.dtos.responsedtos.GenreResponseDTO;
import com.bookstore.models.entities.Genre;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface GenreMapper {

    GenreResponseDTO genreToGenreResponseDTO(Genre genre);
    Genre genreRequestDTOToGenre(GenreRequestDTO genreRequestDTO);
    GenreRequestDTO genreToGenreRequestDTO(Genre genre);
}
