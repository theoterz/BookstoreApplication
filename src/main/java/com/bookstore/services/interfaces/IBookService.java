package com.bookstore.services.interfaces;

import com.bookstore.models.dtos.BookDTO;
import com.bookstore.models.dtos.BookViewDTO;
import com.bookstore.models.entities.Book;

import java.util.List;

public interface IBookService {
    List<BookViewDTO> getAllBooks();
    Book getBookById(Integer id);
    BookViewDTO getBookDTOById(Integer id);
    BookDTO createBook(BookDTO book);
    BookDTO updateBook(BookDTO book);
    void deleteBook(int id);
}
