package com.bookstore.services.interfaces;

import com.bookstore.models.dtos.BookDTO;
import com.bookstore.models.entities.Book;

import java.util.List;

public interface IBookService {
    List<BookDTO> getAllBooks();
    BookDTO getById(Integer id);
    Book createBook(Book book);
    Book updateBook(Book book);
    void deleteBook(int id);
}
