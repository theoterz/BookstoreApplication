package com.bookstore.services.implementations;

import com.bookstore.models.EntityMapper;
import com.bookstore.models.dtos.BookDTO;
import com.bookstore.models.dtos.BookViewDTO;
import com.bookstore.models.entities.Book;
import com.bookstore.repositories.BookRepository;
import com.bookstore.services.interfaces.IBookService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class BookService implements IBookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookViewDTO> getAllBooks() {
        return bookRepository.findAll().stream().map(EntityMapper.INSTANCE::bookToBookViewDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BookViewDTO getById(Integer id) {
        return EntityMapper.INSTANCE.bookToBookViewDTO(bookRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Book with " + id + " not found")));
    }

    @Override
    public BookDTO createBook(BookDTO bookDTO) {
        Book book = EntityMapper.INSTANCE.bookDTOToBook(bookDTO);
        return EntityMapper.INSTANCE.bookToBookDTO(bookRepository.save(book));
    }

    @Override
    @Transactional
    public BookDTO updateBook(BookDTO bookDTO) {

        Book book = EntityMapper.INSTANCE.bookDTOToBook(bookDTO);
        Book fetchedBook = bookRepository.findById(book.getBookId())
                .orElseThrow(() -> new NoSuchElementException("Book with " + book.getBookId() + " not found"));

        fetchedBook.setTitle(book.getTitle());
        fetchedBook.setAuthor(book.getAuthor());
        fetchedBook.setDescription(book.getDescription());
        fetchedBook.setPrice(book.getPrice());
        fetchedBook.setAvailability(book.isAvailability());
        fetchedBook.setGenre(book.getGenre());
        fetchedBook.setIsbn(book.getIsbn());
        fetchedBook.setPublicationYear(book.getPublicationYear());
        fetchedBook.setPublisher(book.getPublisher());

        return EntityMapper.INSTANCE.bookToBookDTO(fetchedBook);
    }

    @Override
    @Transactional
    public void deleteBook(int id) {
        bookRepository.deleteById(id);
    }
}
