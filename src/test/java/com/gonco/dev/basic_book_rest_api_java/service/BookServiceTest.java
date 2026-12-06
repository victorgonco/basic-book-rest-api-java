package com.gonco.dev.basic_book_rest_api_java.service;

import com.gonco.dev.basic_book_rest_api_java.dto.BookRequest;
import com.gonco.dev.basic_book_rest_api_java.dto.BookResponse;
import com.gonco.dev.basic_book_rest_api_java.model.Book;
import com.gonco.dev.basic_book_rest_api_java.repository.BooksRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    private static final int ID = 1;
    private static final BookResponse DUNE = new BookResponse(ID, "Dune", "Frank Herbert", 1965);

    @Mock
    private BooksRepository repository;
    @InjectMocks
    private BookService service;

    @Test
    @DisplayName("getBooks :: Should map entities When the repository returns books Then preserve their order in the response list")
    void mapsTheBookListToResponseDtos() {
        var secondBook = new BookResponse(2, "Foundation", "Isaac Asimov", 1951);
        when(repository.findAll()).thenReturn(List.of(entity(DUNE), entity(secondBook)));

        assertEquals(List.of(DUNE, secondBook), service.getBooks());
    }

    @Test
    @DisplayName("getBooks :: Should list books When the repository is empty Then return an empty list")
    void returnsAnEmptyListWhenTheRepositoryIsEmpty() {
        when(repository.findAll()).thenReturn(List.of());

        assertTrue(service.getBooks().isEmpty());
    }

    @Test
    @DisplayName("getBookById :: Should map a book When the repository finds its ID Then return the response DTO")
    void mapsTheBookFoundById() {
        when(repository.findById(ID)).thenReturn(Optional.of(entity(DUNE)));

        assertEquals(Optional.of(DUNE), service.getBookById(ID));
    }

    @Test
    @DisplayName("getBookById :: Should handle a missing book When the repository has no match Then return an empty Optional")
    void returnsEmptyWhenTheBookIsMissing() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        assertTrue(service.getBookById(ID).isEmpty());
    }

    @Test
    @DisplayName("createBook :: Should save the requested book When creating a book Then return the persisted response DTO")
    void createsAnEntityWithoutAnId() {
        var request = new BookRequest(DUNE.title(), DUNE.author(), DUNE.yearPublished());
        when(repository.save(any(Book.class))).thenReturn(entity(DUNE));

        assertEquals(DUNE, service.createBook(request));

        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        verify(repository).save(captor.capture());
        Book bookSaveCaptured = captor.getValue();
        assertEquals(DUNE.author(), bookSaveCaptured.getAuthor());
        assertEquals(DUNE.title(), bookSaveCaptured.getTitle());
        assertEquals(DUNE.yearPublished(), bookSaveCaptured.getYearPublished());
    }

    @Test
    @DisplayName("updateBook :: Should update title and author When the book exists Then save it with the original publication year")
    void updatesTheTitleAndAuthorOfTheExistingEntity() {
        Book existing = entity(DUNE);
        when(repository.findById(ID)).thenReturn(Optional.of(existing));
        var request = new BookRequest("Dune Messiah", "F. Herbert", null);

        assertTrue(service.updateBook(ID, request));
        assertEquals(ID, existing.getId());
        assertEquals(request.title(), existing.getTitle());
        assertEquals(request.author(), existing.getAuthor());
        assertEquals(DUNE.yearPublished(), existing.getYearPublished());
        verify(repository).save(existing);
    }

    @Test
    @DisplayName("updateBook :: Should stop an update When the book is missing Then return false without saving")
    void skipsSavingWhenTheBookToUpdateIsMissing() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        assertFalse(service.updateBook(ID, new BookRequest("Dune Messiah", "Frank Herbert", null)));
        verify(repository, never()).save(any(Book.class));
    }

    @Test
    @DisplayName("deleteBook :: Should delete a book When the repository finds it Then return true")
    void deletesTheExistingEntity() {
        Book existing = entity(DUNE);
        when(repository.findById(ID)).thenReturn(Optional.of(existing));

        assertTrue(service.deleteBook(ID));
        verify(repository).delete(existing);
    }

    @Test
    @DisplayName("deleteBook :: Should skip deletion When the book is missing Then return false")
    void skipsDeletionWhenTheBookIsMissing() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        assertFalse(service.deleteBook(ID));
        verify(repository).findById(ID);
        verifyNoMoreInteractions(repository);
    }

    private static Book entity(BookResponse response) {
        Book book = new Book();
        book.setId(response.id());
        book.setTitle(response.title());
        book.setAuthor(response.author());
        book.setYearPublished(response.yearPublished());
        return book;
    }
}
