package com.bookstore.data.providers;

import com.bookstore.models.dtos.requestdtos.BookRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.Genre;
import net.datafaker.providers.base.AbstractProvider;
import net.datafaker.providers.base.BaseProviders;

import java.util.HashSet;
import java.util.Set;


public class BookProvider extends AbstractProvider<BaseProviders> {

    private static final String pattern = "\\d{13}";
    private static final Set<String> createdIsbn = new HashSet<>();

    public BookProvider(BaseProviders faker) {
        super(faker);
    }

    public Book generateBook(Genre genre) {

        return Book
                .builder()
                .title(faker.book().title())
                .author(faker.book().author())
                .price(faker.number().randomDouble(2, 4L, 30L))
                .available(faker.bool().bool())
                .genre(genre)
                .isbn(generateIsbn())
                .publicationYear(faker.date().birthdayLocalDate())
                .publisher(faker.book().publisher())
                .favoriteBy(new HashSet<>())
                .build();
    }

    public BookRequestDTO generatePostRequestDTO(int genreId) {

        return BookRequestDTO
                .builder()
                .title(faker.book().title())
                .author(faker.book().author())
                .price(faker.number().randomDouble(2, 4L, 30L))
                .available(faker.bool().bool())
                .genreId(genreId)
                .isbn(generateIsbn())
                .publicationYear(faker.date().birthdayLocalDate())
                .publisher(faker.book().publisher())
                .build();
    }

    public BookRequestDTO generatePutRequestDTO(int bookId, int genreId) {
        return BookRequestDTO
                .builder()
                .bookId(bookId)
                .title(faker.book().title())
                .author(faker.book().author())
                .price(faker.number().randomDouble(2, 4L, 30L))
                .available(faker.bool().bool())
                .genreId(genreId)
                .publicationYear(faker.date().birthdayLocalDate())
                .publisher(faker.book().publisher())
                .build();
    }

    public BookResponseDTO generateResponseDTO() {
        return new BookResponseDTO(
                faker.random().nextInt(1,100),
                faker.book().title(),
                faker.book().author(),
                "",
                faker.number().randomDouble(2, 4L, 30L),
                faker.bool().bool(),
                faker.book().genre()
        );
    }
    
    private String generateIsbn() {
        String isbn;
        do {
            isbn = faker.regexify(pattern);
        }while (createdIsbn.contains(isbn));
        createdIsbn.add(isbn);
        
        return  isbn;
    }
}
