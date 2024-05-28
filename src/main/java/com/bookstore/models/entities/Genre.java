package com.bookstore.models.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "genres")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Genre {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "genre_id")
    private Integer genreId;

    @Column
    private String name;
}
