package com.bookstore.services.implementations;

import com.bookstore.models.dtos.BookDTO;
import com.bookstore.models.dtos.BookViewDTO;
import com.bookstore.models.entities.Book;
import com.bookstore.models.entities.Genre;
import com.bookstore.models.modelmappers.BookMapper;
import com.bookstore.repositories.BookRepository;
import com.bookstore.services.interfaces.IBookService;
import com.bookstore.services.interfaces.IGenreService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class BookService implements IBookService {

    private final BookMapper bookMapper;
    private final IGenreService genreService;
    private final BookRepository bookRepository;

    public BookService(BookMapper bookMapper, BookRepository bookRepository, GenreService genreService) {
        this.bookMapper = bookMapper;
        this.genreService = genreService;
        this.bookRepository = bookRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookViewDTO> getAllBooks() {
        return bookRepository.findAll().stream().map(bookMapper::bookToBookViewDTO).toList();
    }

    @Override
    @Transactional
    public Book getBookById(Integer id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Book with " + id + " not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public BookViewDTO getBookDTOById(Integer id) {
        return bookMapper.bookToBookViewDTO(bookRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Book with " + id + " not found")));
    }

    @Override
    @Transactional
    public BookDTO createBook(BookDTO bookDTO) {

        Genre genre = genreService.getGenreById(bookDTO.getGenreId());

        Book book = bookMapper.bookDTOToBook(bookDTO);
        book.setGenre(genre);
        return bookMapper.bookToBookDTO(bookRepository.save(book));
    }

    @Override
    @Transactional
    public BookDTO updateBook(BookDTO bookDTO) {

        Book fetchedBook = bookRepository.findById(bookDTO.getBookId())
                .orElseThrow(() -> new NoSuchElementException("Book with id " + bookDTO.getBookId() + " not found"));

        Genre genre = genreService.getGenreById(bookDTO.getGenreId());

        Book book = bookMapper.bookDTOToBook(bookDTO);


        fetchedBook.setTitle(book.getTitle());
        fetchedBook.setAuthor(book.getAuthor());
        fetchedBook.setDescription(book.getDescription());
        fetchedBook.setPrice(book.getPrice());
        fetchedBook.setAvailability(book.isAvailability());
        fetchedBook.setGenre(genre);
        fetchedBook.setIsbn(book.getIsbn());
        fetchedBook.setPublicationYear(book.getPublicationYear());
        fetchedBook.setPublisher(book.getPublisher());

        return bookMapper.bookToBookDTO(fetchedBook);
    }

    @Override
    @Transactional
    public void deleteBook(int id) {
        bookRepository.deleteById(id);
    }
}
