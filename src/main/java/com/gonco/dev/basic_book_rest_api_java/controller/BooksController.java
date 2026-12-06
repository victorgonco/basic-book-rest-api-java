package com.gonco.dev.basic_book_rest_api_java.controller;

import com.gonco.dev.basic_book_rest_api_java.dto.BookRequest;
import com.gonco.dev.basic_book_rest_api_java.dto.BookResponse;
import com.gonco.dev.basic_book_rest_api_java.service.BookService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BooksController {

    private final BookService bookService;

    public BooksController(final BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<BookResponse> getBooks() {
        return bookService.getBooks();
    }

    @GetMapping("{id}")
    public ResponseEntity<BookResponse> getBookById(@PathVariable @NotNull Integer id) {
        return ResponseEntity.of(bookService.getBookById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse createABook(@RequestBody @Valid BookRequest request) {
        return bookService.createBook(request);
    }

    @PutMapping("{id}")
    public ResponseEntity<Void> updateABook(@PathVariable Integer id, @RequestBody @Valid BookRequest request) {
        return bookService.updateBook(id, request)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteABook(@PathVariable Integer id) {
        return bookService.deleteBook(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
