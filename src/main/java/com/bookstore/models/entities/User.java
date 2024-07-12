package com.bookstore.models.entities;

import com.bookstore.enums.Role;
import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Table(name = "users")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private Role role;

    @ManyToMany
    @JoinTable(
            name = "user_favorite_books",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "book_id"),
            uniqueConstraints = {@UniqueConstraint(columnNames = {"user_id", "book_id"})}
    )
    private Set<Book> favoriteBooks;

    public void addFavoriteBook(Book book) {
        this.favoriteBooks.add(book);
        book.getFavoriteBy().add(this);
    }

    public void removeFavoriteBook(Book book) {
        this.favoriteBooks.remove(book);
        book.getFavoriteBy().remove(this);
    }
}
