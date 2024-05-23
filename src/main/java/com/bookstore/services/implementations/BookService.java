package com.bookstore.services.implementations;

import com.bookstore.models.EntityMapper;
import com.bookstore.models.dtos.BookDTO;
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
    public List<BookDTO> getAllBooks() {
        return bookRepository.findAll().stream().map(EntityMapper.INSTANCE::bookToBookDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BookDTO getById(Integer id) {
        return EntityMapper.INSTANCE.bookToBookDTO(bookRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Book with " + id + " not found")));
    }

    @Override
    public Book createBook(Book book) {
        return bookRepository.save(book);
    }

    @Override
    public Book updateBook(Book book) {
        return bookRepository.save(book);
    }

    @Override
    @Transactional
    public void deleteBook(int id) {
        bookRepository.deleteById(id);
    }
}
