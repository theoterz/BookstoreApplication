package com.bookstore.controllers;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.BookRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.services.interfaces.IBookService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BooksController {

    private final IBookService bookService;

    public BooksController(IBookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<BookResponseDTO> getBooks() {
        return bookService.getAllBooks();
    }

    @GetMapping("/{id}")
    public BookResponseDTO getBookById(@PathVariable int id) {
        return bookService.getBookDTOById(id);
    }

    @PostMapping
    public BookRequestDTO createBook(@Validated(OnCreate.class) @RequestBody BookRequestDTO bookDTO)
            throws DuplicateEntityException {
        return bookService.createBook(bookDTO);
    }

    @DeleteMapping("/{id}")
    public void deleteBook(@PathVariable int id)
    {
        bookService.deleteBook(id);
    }

    @PutMapping
    public BookRequestDTO updateBook(@Validated(OnUpdate.class) @RequestBody BookRequestDTO bookDTO) {
        return bookService.updateBook(bookDTO);
    }
}
