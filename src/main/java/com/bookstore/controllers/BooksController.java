package com.bookstore.controllers;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.BookRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.security.annotations.IsAdmin;
import com.bookstore.security.annotations.IsUser;
import com.bookstore.services.interfaces.IBookService;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/books")
public class BooksController {

  private final IBookService bookService;

  public BooksController(IBookService bookService) {
    this.bookService = bookService;
  }

  @IsUser
  @GetMapping
  public ResponseEntity<Page<BookResponseDTO>> getBooks(
      @RequestParam(name = "bookTitle", required = false) String bookTitle,
      @RequestParam(name = "authorName", required = false) String authorName,
      @RequestParam(name = "genreName", required = false) String genreName,
      @RequestParam(name = "minPrice", required = false) @Positive Double minPrice,
      @RequestParam(name = "maxPrice", required = false) @Positive Double maxPrice,
      Pageable pageable) {
    return ResponseEntity.ok()
        .body(
            bookService.getAllBooks(
                bookTitle, authorName, genreName, minPrice, maxPrice, pageable));
  }

  @IsUser
  @GetMapping("/{id}")
  public ResponseEntity<BookResponseDTO> getBookById(@PathVariable int id) {

    return ResponseEntity.ok().body(bookService.getBookDTOById(id));
  }

  @IsAdmin
  @PostMapping
  public ResponseEntity<BookRequestDTO> createBook(
      @Validated(OnCreate.class) @RequestBody BookRequestDTO bookDTO)
      throws DuplicateEntityException {

    BookRequestDTO newBook = bookService.createBook(bookDTO);

    return ResponseEntity.created(
            ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(newBook.getBookId())
                .toUri())
        .body(newBook);
  }

  @IsAdmin
  @DeleteMapping("/{id}")
  public ResponseEntity<BookResponseDTO> deleteBook(@PathVariable int id) {
    bookService.deleteBook(id);

    return ResponseEntity.noContent().build();
  }

  @IsAdmin
  @PutMapping
  public ResponseEntity<BookRequestDTO> updateBook(
      @Validated(OnUpdate.class) @RequestBody BookRequestDTO bookDTO) {

    return ResponseEntity.ok().body(bookService.updateBook(bookDTO));
  }
}
