package com.bookstore.controllers;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.BookRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.services.interfaces.IBookService;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Pageable;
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
    public List<BookResponseDTO> getBooks(@RequestParam(name = "bookTitle", required = false) String bookTitle,
                                          @RequestParam(name = "authorName", required = false) String authorName,
                                          @RequestParam(name = "genreName", required = false) String genreName,
                                          @RequestParam(name = "minPrice", required = false) @Positive Double minPrice,
                                          @RequestParam(name = "maxPrice", required = false) @Positive Double maxPrice,
                                          @RequestParam(name = "page", required = false) Integer page,
                                          @RequestParam(name = "size", required = false) Integer size,
                                          @RequestParam(name = "sort", required = false) String sort,
                                          Pageable pageable) {
        return bookService.getAllBooks(bookTitle, authorName, genreName, minPrice, maxPrice, pageable);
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
