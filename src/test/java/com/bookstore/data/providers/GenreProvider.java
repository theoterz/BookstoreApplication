package com.bookstore.data.providers;

import com.bookstore.models.dtos.requestdtos.GenreRequestDTO;
import com.bookstore.models.entities.Genre;
import net.datafaker.providers.base.AbstractProvider;
import net.datafaker.providers.base.BaseProviders;

import java.util.HashSet;
import java.util.Set;

public class GenreProvider extends AbstractProvider<BaseProviders> {

    private static final Set<String> createdNames = new HashSet<>();

    public GenreProvider(BaseProviders faker) {
        super(faker);
    }

    public Genre generateGenre() {

        return Genre
                .builder()
                .name(generateGenreName())
                .build();
    }

    public GenreRequestDTO generatePostRequestDTO() {

        return GenreRequestDTO
                .builder()
                .name(generateGenreName())
                .build();
    }

    public GenreRequestDTO generatePutRequestDTO(int genreId) {
        return  GenreRequestDTO
                .builder()
                .genreId(genreId)
                .name(generateGenreName())
                .build();
    }

    private String generateGenreName() {

        String name;
        do {
            name = faker.book().genre();
        }while (createdNames.contains(name));
        createdNames.add(name);

        return name;
    }
}
