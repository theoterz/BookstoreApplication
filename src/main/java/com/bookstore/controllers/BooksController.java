package com.bookstore.controllers;

import com.bookstore.models.dtos.BookDTO;
import com.bookstore.models.dtos.BookViewDTO;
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
    public List<BookViewDTO> getBooks() {
        return bookService.getAllBooks();
    }

    @GetMapping("/{id}")
    public BookViewDTO getBookById(@PathVariable int id) {
        return bookService.getBookDTOById(id);
    }

    @PostMapping
    public BookDTO createBook(@Validated(OnCreate.class) @RequestBody BookDTO bookDTO) {
        return bookService.createBook(bookDTO);
    }

    @DeleteMapping("/{id}")
    public void deleteBook(@PathVariable int id)
    {
        bookService.deleteBook(id);
    }

    @PutMapping
    public BookDTO updateBook(@Validated(OnUpdate.class) @RequestBody BookDTO bookDTO) {
        return bookService.updateBook(bookDTO);
    }
}
