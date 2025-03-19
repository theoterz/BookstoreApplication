package com.bookstore.controllers;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.models.dtos.requestdtos.BookRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.validation.OnCreate;
import com.bookstore.models.validation.OnUpdate;
import com.bookstore.security.annotations.IsAdmin;
import com.bookstore.security.annotations.IsUser;
import com.bookstore.services.interfaces.IBookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/books")
@Tag(name = "Books")
@SecurityRequirement(name = "oauth2")
public class BooksController {

  private final IBookService bookService;

  public BooksController(IBookService bookService) {
    this.bookService = bookService;
  }

  @IsUser
  @GetMapping
  @Operation(summary = "Get all books")
  public ResponseEntity<Page<BookResponseDTO>> getBooks(
      @Parameter(example = "Lord") @RequestParam(name = "bookTitle", required = false) String bookTitle,
      @Parameter(example = "Tolkien") @RequestParam(name = "authorName", required = false) String authorName,
      @Parameter(example = "Fantasy") @RequestParam(name = "genreName", required = false) String genreName,
      @Parameter(example = "9.99") @RequestParam(name = "minPrice", required = false) @Positive Double minPrice,
      @Parameter(example = "19.99") @RequestParam(name = "maxPrice", required = false) @Positive Double maxPrice,
      Pageable pageable) {
    return ResponseEntity.ok()
        .body(
            bookService.getAllBooks(
                bookTitle, authorName, genreName, minPrice, maxPrice, pageable));
  }

  @IsUser
  @GetMapping("/{id}")
  @Operation(summary = "Get a book by id")
  public ResponseEntity<BookResponseDTO> getBookById(@Parameter(required = true, example = "1")@PathVariable int id) {

    return ResponseEntity.ok().body(bookService.getBookDTOById(id));
  }

  @IsAdmin
  @PostMapping
  @Operation(summary = "Create a book")
  @ApiResponses(
          value = {
                  @ApiResponse(
                          responseCode = "200"
                  ),
                  @ApiResponse(
                          responseCode = "400",
                          description = "Bad Request",
                          content = {
                                  @Content(
                                          mediaType = MediaType.APPLICATION_JSON_VALUE,
                                          schema = @Schema(implementation = ErrorResponse.class)
                                  )
                          }
                  ),
                  @ApiResponse(
                          responseCode = "403",
                          description = "Forbidden",
                          content = {
                                  @Content(
                                          mediaType = MediaType.APPLICATION_JSON_VALUE,
                                          schema = @Schema(implementation = ErrorResponse.class)
                                  )}
                  )
          })
  public ResponseEntity<BookRequestDTO> createBook(
          @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Book to be created", required = true,
                  content = @Content(schema = @Schema(implementation = BookRequestDTO.class), examples = {
                          @ExampleObject(value = """
                                  {
                                  "title": "The Lord of the Rings",
                                  "author": "R. R. Tolkien",
                                  "genreId": "1",
                                  "price": "19.99",
                                  "isbn": "8318139481941"
                                  }
                                  """)
                  })
          )
          @Validated(OnCreate.class) @RequestBody BookRequestDTO bookDTO)
          throws DuplicateEntityException
  {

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
  @Operation(summary = "Delete a book")
  public ResponseEntity<BookResponseDTO> deleteBook(@Parameter(required = true, example = "1")@PathVariable int id) {
    bookService.deleteBook(id);

    return ResponseEntity.noContent().build();
  }

  @IsAdmin
  @PutMapping
  @Operation(summary = "Update a book")
  public ResponseEntity<BookRequestDTO> updateBook(
      @Validated(OnUpdate.class) @RequestBody BookRequestDTO bookDTO) {

    return ResponseEntity.ok().body(bookService.updateBook(bookDTO));
  }
}
