package com.bookstore.services.implementations;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.exceptions.ForeignKeyReferenceException;
import com.bookstore.models.dtos.requestdtos.GenreRequestDTO;
import com.bookstore.models.dtos.responsedtos.GenreResponseDTO;
import com.bookstore.models.entities.Genre;
import com.bookstore.models.modelmappers.GenreMapper;
import com.bookstore.repositories.GenreRepository;
import com.bookstore.services.interfaces.IGenreService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class GenreService implements IGenreService {

    private final GenreMapper genreMapper;
    private final GenreRepository genreRepository;

    public GenreService(GenreMapper genreMapper, GenreRepository genreRepository) {
        this.genreMapper = genreMapper;
        this.genreRepository = genreRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<GenreResponseDTO> getGenres() {
        return genreRepository.findAllGenreDTOs();
    }

    @Override
    @Transactional(readOnly = true)
    public Genre getGenreByName(String genreName) {
        return genreRepository.findByName(genreName)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.GENRE_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public Genre getGenreById(int genreId) {
        return genreRepository.findById(genreId)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.GENRE_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public GenreResponseDTO getGenreDTOById(int genreId) {
        return genreRepository.findDTOById(genreId)
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.GENRE_NOT_FOUND));
    }

    @Override
    @Transactional
    public GenreRequestDTO createGenre(GenreRequestDTO genreRequestDTO) throws DuplicateEntityException {

        if (genreRepository.existsByName(genreRequestDTO.getName()))
            throw new DuplicateEntityException(ErrorMessages.GENRE_ALREADY_EXISTS);

        Genre genre = genreMapper.genreRequestDTOToGenre(genreRequestDTO);

        genreRepository.save(genre);
        return genreMapper.genreToGenreRequestDTO(genre);
    }

    @Override
    @Transactional
    public GenreRequestDTO updateGenre(GenreRequestDTO genreRequestDTO) {

        Genre fetchedGenre = genreRepository.findById(genreRequestDTO.getGenreId())
                .orElseThrow(() -> new NoSuchElementException(ErrorMessages.GENRE_NOT_FOUND));

        fetchedGenre.setName(genreRequestDTO.getName());

        return genreMapper.genreToGenreRequestDTO(fetchedGenre);
    }

    @Override
    @Transactional
    public void deleteGenre(int genreId) throws ForeignKeyReferenceException {

        if (genreRepository.genreReferencedByBook(genreId))
            throw new ForeignKeyReferenceException(ErrorMessages.GENRE_REFERENCED_BY_BOOKS);

        genreRepository.deleteById(genreId);
    }
}
