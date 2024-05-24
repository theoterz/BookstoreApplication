package com.bookstore.controllers;

import com.bookstore.models.dtos.BookDTO;
import com.bookstore.models.dtos.BookViewDTO;
import com.bookstore.services.interfaces.IBookService;
import jakarta.validation.Valid;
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
    public List<BookViewDTO> getBooks() {
        return bookService.getAllBooks();
    }

    @GetMapping("/{id}")
    public BookViewDTO getBookById(@PathVariable int id) {
        return bookService.getById(id);
    }

    @PostMapping
    public BookDTO createBook(@Valid @RequestBody BookDTO bookDTO) {
        return bookService.createBook(bookDTO);
    }

    @DeleteMapping("/{id}")
    public void deleteBook(@PathVariable int id)
    {
        bookService.deleteBook(id);
    }

    @PutMapping
    public BookDTO updateBook(@Valid @RequestBody BookDTO bookDTO) {
        return bookService.updateBook(bookDTO);
    }
}
