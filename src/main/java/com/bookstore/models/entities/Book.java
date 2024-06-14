package com.bookstore.models.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "books")
@Data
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
    private boolean availability;

    @ManyToOne
    @JoinColumn(name = "genre_id")
    private Genre genre;

    @Column(unique = true, nullable = false)
    private String isbn;

    @Column
    private LocalDate publicationYear;

    @Column
    private String publisher;
}
