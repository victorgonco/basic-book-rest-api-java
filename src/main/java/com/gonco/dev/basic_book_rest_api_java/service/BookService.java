package com.gonco.dev.basic_book_rest_api_java.service;

import com.gonco.dev.basic_book_rest_api_java.dto.BookRequest;
import com.gonco.dev.basic_book_rest_api_java.dto.BookResponse;
import com.gonco.dev.basic_book_rest_api_java.model.Book;
import com.gonco.dev.basic_book_rest_api_java.repository.BooksRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    private final BooksRepository booksRepository;

    public BookService(BooksRepository booksRepository) {
        this.booksRepository = booksRepository;
    }

    public List<BookResponse> getBooks() {
        return booksRepository.findAll().stream()
                .map(BookService::toResponse)
                .toList();
    }

    public Optional<BookResponse> getBookById(Integer id) {
        return booksRepository.findById(id).map(BookService::toResponse);
    }

    public BookResponse createBook(BookRequest request) {
        Book book = new Book();
        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setYearPublished(request.yearPublished());
        return toResponse(booksRepository.save(book));
    }

    @Transactional
    public boolean updateBook(Integer id, BookRequest request) {
        Book book = booksRepository.findById(id).orElse(null);
        if (book == null) {
            return false;
        }

        book.setTitle(request.title());
        book.setAuthor(request.author());
        booksRepository.save(book);
        return true;
    }

    @Transactional
    public boolean deleteBook(Integer id) {
        Book book = booksRepository.findById(id).orElse(null);
        if (book == null) {
            return false;
        }

        booksRepository.delete(book);
        return true;
    }

    private static BookResponse toResponse(Book book) {
        return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(), book.getYearPublished());
    }
}
