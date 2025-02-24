package com.bookstore.services.implementations;

import static com.bookstore.utils.UtilConstants.BOOK_CACHE;

import com.bookstore.exceptions.DuplicateEntityException;
import com.bookstore.exceptions.ErrorMessages;
import com.bookstore.models.dtos.requestdtos.BookRequestDTO;
import com.bookstore.models.dtos.responsedtos.BookResponseDTO;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.Genre;
import com.bookstore.models.modelmappers.BookMapper;
import com.bookstore.repositories.BookRepository;
import com.bookstore.services.interfaces.IBookService;
import com.bookstore.services.interfaces.IGenreService;
import com.bookstore.specifications.BookSpecifications;
import java.util.HashSet;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookService implements IBookService {

  private final BookMapper bookMapper;
  private final CacheService cacheService;
  private final IGenreService genreService;
  private final BookRepository bookRepository;

  @Override
  @Cacheable(value = BOOK_CACHE)
  @Transactional(readOnly = true)
  public Page<BookResponseDTO> getAllBooks(
      String bookTitle,
      String authorName,
      String genreName,
      Double minPrice,
      Double maxPrice,
      Pageable pageable) {

    Specification<Book> specification =
        BookSpecifications.hasTitle(bookTitle)
            .and(BookSpecifications.hasAuthor(authorName))
            .and(BookSpecifications.hasGenre(genreName))
            .and(BookSpecifications.hasMinimumPrice(minPrice))
            .and(BookSpecifications.hasMaximumPrice(maxPrice));

    return bookRepository.findAll(specification, pageable).map(bookMapper::bookToBookResponseDTO);
  }

  @Override
  @Transactional(readOnly = true)
  public Book getBookById(Integer id) {
    return bookRepository
        .findById(id)
        .orElseThrow(() -> new NoSuchElementException(ErrorMessages.BOOK_NOT_FOUND));
  }

  @Override
  @Transactional(readOnly = true)
  public BookResponseDTO getBookDTOById(Integer id) {
    return bookMapper.bookToBookResponseDTO(
        bookRepository
            .findById(id)
            .orElseThrow(() -> new NoSuchElementException(ErrorMessages.BOOK_NOT_FOUND)));
  }

  @Override
  @Transactional
  public BookRequestDTO createBook(BookRequestDTO bookDTO) throws DuplicateEntityException {

    if (bookRepository.existsByIsbn(bookDTO.getIsbn())) {
      throw new DuplicateEntityException(ErrorMessages.BOOK_ISBN_REGISTERED);
    }

    Genre genre = genreService.getGenreById(bookDTO.getGenreId());

    Book book = bookMapper.bookRequestDTOToBook(bookDTO);
    book.setGenre(genre);

    bookRepository.save(book);
    return bookMapper.bookToBookRequestDTO(book);
  }

  @Override
  @Transactional
  public BookRequestDTO updateBook(BookRequestDTO bookDTO) {

    Book fetchedBook =
        bookRepository
            .findById(bookDTO.getBookId())
            .orElseThrow(() -> new NoSuchElementException(ErrorMessages.BOOK_NOT_FOUND));

    Genre genre = genreService.getGenreById(bookDTO.getGenreId());

    Book book = bookMapper.bookRequestDTOToBook(bookDTO);

    fetchedBook.setTitle(book.getTitle());
    fetchedBook.setAuthor(book.getAuthor());
    fetchedBook.setDescription(book.getDescription());
    fetchedBook.setPrice(book.getPrice());
    fetchedBook.setAvailable(book.isAvailable());
    fetchedBook.setGenre(genre);
    fetchedBook.setPublicationYear(book.getPublicationYear());
    fetchedBook.setPublisher(book.getPublisher());

    cacheService.clearCache(BOOK_CACHE);

    return bookMapper.bookToBookRequestDTO(fetchedBook);
  }

  @Override
  @Transactional
  public void deleteBook(int id) {

    Book book =
        bookRepository
            .findById(id)
            .orElseThrow(() -> new NoSuchElementException(ErrorMessages.BOOK_NOT_FOUND));

    new HashSet<>(book.getFavoriteBy()).forEach(book::removeUser);

    bookRepository.deleteById(id);
    cacheService.clearCache(BOOK_CACHE);
  }
}
