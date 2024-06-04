package com.bookstore.specifications;

import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.Genre;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

public class BookSpecifications {

    private BookSpecifications() {
        throw new IllegalStateException(ErrorMessages.UTIL_CLASS);
    }

    public static Specification<Book> hasTitle(String bookTitle) {
        return (root, query, criteriaBuilder) -> {
            if (bookTitle != null)
                return criteriaBuilder.like(root.<String>get("title"), "%" + bookTitle + "%");
            else
                return criteriaBuilder.isTrue(criteriaBuilder.literal(true));
        };
    }

    public static Specification<Book> hasAuthor(String authorName) {
        return (root, query, criteriaBuilder) -> {
            if (authorName != null)
                return criteriaBuilder.like(root.<String>get("author"), "%" + authorName + "%");
            else
                return criteriaBuilder.isTrue(criteriaBuilder.literal(true));
        };
    }

    public static Specification<Book> hasGenre(String genreName) {
        return (root, query, criteriaBuilder) -> {
            if (genreName != null)
            {
                Join<Book, Genre> genreJoin = root.join("genre");
                return criteriaBuilder.equal(genreJoin.<String>get("name"), genreName);
            }
            else
                return criteriaBuilder.isTrue(criteriaBuilder.literal(true));
        };
    }

    public static Specification<Book> hasMinimumPrice(Double price) {
        return (root, query, criteriaBuilder) -> {
            if (price != null)
                return criteriaBuilder.greaterThanOrEqualTo(root.<Double>get("price"), price);
            else
                return criteriaBuilder.isTrue(criteriaBuilder.literal(true));
        };
    }

    public static Specification<Book> hasMaximumPrice(Double price) {
        return (root, query, criteriaBuilder) -> {
            if (price != null)
                return criteriaBuilder.lessThanOrEqualTo(root.<Double>get("price"), price);
            else
                return criteriaBuilder.isTrue(criteriaBuilder.literal(true));
        };
    }
}
