package com.bookstore.services.interfaces;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.BookRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.entities.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface IBookService {
    Page<BookResponseDTO> getAllBooks(String bookTitle, String authorName, String genreName, Double minPrice,
                                      Double maxPrice, Pageable pageable);
    Book getBookById(Integer id);
    BookResponseDTO getBookDTOById(Integer id);
    BookRequestDTO createBook(BookRequestDTO book) throws DuplicateEntityException;
    BookRequestDTO updateBook(BookRequestDTO book);
    void deleteBook(int id);
}
