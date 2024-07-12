package com.bookstore.models.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;

@Entity
@Table(name = "books")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "book_id")
    private Integer bookId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Column
    private String description;

    @Column(nullable = false)
    private double price;

    @Column
    private boolean available;

    @ManyToOne
    @JoinColumn(name = "genre_id")
    @OnDelete(action = OnDeleteAction.NO_ACTION)
    private Genre genre;

    @Column(unique = true, nullable = false)
    private String isbn;

    @Column
    private LocalDate publicationYear;

    @Column
    private String publisher;

    @ManyToMany(mappedBy = "favoriteBooks")
    private Set<User> favoriteBy;

    @Transactional
    public void removeUser(User user) {
        this.favoriteBy.remove(user);
        user.getFavoriteBooks().remove(this);
    }
}
