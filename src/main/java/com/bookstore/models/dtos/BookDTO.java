package com.bookstore.models.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookDTO{

    private Integer bookId;
    private String title;
    private String author;
    private String description;
    private double price;
    private boolean availability;
}
