package com.gonco.dev.basic_book_rest_api_java.controller;

import com.gonco.dev.basic_book_rest_api_java.dto.BookRequest;
import com.gonco.dev.basic_book_rest_api_java.dto.BookResponse;
import com.gonco.dev.basic_book_rest_api_java.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class BooksControllerTest {

    private static final String BOOKS_PATH = "/api/books";
    private static final int BOOK_ID = 1;
    private static final BookResponse BOOK = new BookResponse(BOOK_ID, "Dune", "Frank Herbert", 1965);
    private static final String UPDATE_JSON = """
            {"title":"Dune Messiah","author":"Frank Herbert", "yearPublished": 1234}
            """;

    @Mock
    private BookService bookService;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new BooksController(bookService)).build();
    }

    @Test
    @DisplayName("getBooks :: Should list books When the service returns results Then serialize them as response DTOs")
    void listsBooksAsResponseDtos() throws Exception {
        when(bookService.getBooks()).thenReturn(List.of(BOOK));

        mvc.perform(get(BOOKS_PATH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(BOOK_ID))
                .andExpect(jsonPath("$[0].title").value("Dune"))
                .andExpect(jsonPath("$[0].author").value("Frank Herbert"))
                .andExpect(jsonPath("$[0].yearPublished").value(1965));
    }

    @Test
    @DisplayName("getBookById :: Should return a book When the service finds its ID Then respond with HTTP 200")
    void returnsTheBookForAnExistingId() throws Exception {
        when(bookService.getBookById(BOOK_ID)).thenReturn(Optional.of(BOOK));

        mvc.perform(get(BOOKS_PATH + "/{id}", BOOK_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(BOOK_ID));
    }

    @Test
    @DisplayName("getBookById :: Should handle an unknown ID When the service returns no book Then respond with HTTP 404")
    void returnsNotFoundForAnUnknownId() throws Exception {
        when(bookService.getBookById(BOOK_ID)).thenReturn(Optional.empty());

        mvc.perform(get(BOOKS_PATH + "/{id}", BOOK_ID)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("createABook :: Should accept a book When title and author have 50 characters and the year is zero Then respond with HTTP 201")
    void createsABookAtTheValidationBoundaries() throws Exception {
        String title = "T".repeat(50);
        String author = "A".repeat(50);
        var request = new BookRequest(title, author, 0);
        when(bookService.createBook(request)).thenReturn(new BookResponse(BOOK_ID, title, author, 0));

        mvc.perform(post(BOOKS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"%s","author":"%s","yearPublished":0}
                                """.formatted(title, author)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(BOOK_ID))
                .andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.author").value(author))
                .andExpect(jsonPath("$.yearPublished").value(0));
    }

    @ParameterizedTest
    @DisplayName("createABook :: Should reject a book When a request field is invalid Then return HTTP 400 without calling the service")
    @MethodSource("invalidCreateRequests")
    void rejectsInvalidBooksBeforeCallingTheService(String body, String field) throws Exception {
        mvc.perform(post(BOOKS_PATH).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(result -> {
                    var error = assertInstanceOf(MethodArgumentNotValidException.class,
                            result.getResolvedException());
                    assertNotNull(error.getBindingResult().getFieldError(field));
                });

        verifyNoInteractions(bookService);
    }

    private static Stream<Arguments> invalidCreateRequests() {
        return Stream.of(
                Arguments.of("""
                        {"title":null,"author":"Frank Herbert","yearPublished":1965}
                        """, "title"),
                Arguments.of("""
                        {"title":"Dune","yearPublished":1965}
                        """, "author"),
                Arguments.of("""
                        {"title":"Dune","author":"Frank Herbert"}
                        """, "yearPublished"),
                Arguments.of("""
                        {"title":"Dune","author":"Frank Herbert","yearPublished":null}
                        """, "yearPublished"),
                Arguments.of("""
                        {"title":"%s","author":"Frank Herbert","yearPublished":1965}
                        """.formatted("T".repeat(51)), "title"),
                Arguments.of("""
                        {"title":"Dune","author":"%s","yearPublished":1965}
                        """.formatted("A".repeat(51)), "author"),
                Arguments.of("""
                        {"title":"Dune","author":"Frank Herbert","yearPublished":-1}
                        """, "yearPublished")
        );
    }

    @Test
    @DisplayName("updateABook :: Should accept an update When the request is valid Then respond with HTTP 204 and an empty body")
    void acceptsAValidUpdateWithNoContent() throws Exception {
        var request = new BookRequest("Dune Messiah", "Frank Herbert", 1234);
        when(bookService.updateBook(BOOK_ID, request)).thenReturn(true);

        mvc.perform(put(BOOKS_PATH + "/{id}", BOOK_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UPDATE_JSON))
                .andExpectAll(
                        status().isNoContent(),
                        result -> assertEquals("", result.getResponse().getContentAsString())
                );
    }

    @Test
    @DisplayName("updateABook :: Should reject an update When required fields are missing Then return HTTP 400 without calling the service")
    void rejectsAnInvalidUpdateBeforeCallingTheService() throws Exception {
        mvc.perform(put(BOOKS_PATH + "/{id}", BOOK_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Dune"}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookService);
    }

    @Test
    @DisplayName("updateABook :: Should handle a missing book When the service cannot update it Then respond with HTTP 404")
    void returnsNotFoundWhenUpdatingAnUnknownBook() throws Exception {
        var request = new BookRequest("Dune Messiah", "Frank Herbert", 1234);
        when(bookService.updateBook(BOOK_ID, request)).thenReturn(false);

        mvc.perform(put(BOOKS_PATH + "/{id}", BOOK_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UPDATE_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("deleteABook :: Should delete a book When the service accepts the ID Then respond with HTTP 204")
    void deletesAnExistingBook() throws Exception {
        when(bookService.deleteBook(BOOK_ID)).thenReturn(true);

        mvc.perform(delete(BOOKS_PATH + "/{id}", BOOK_ID)).andExpect(status().isNoContent());
        verify(bookService).deleteBook(BOOK_ID);
    }

    @Test
    @DisplayName("deleteABook :: Should handle an unknown ID When the service cannot delete it Then respond with HTTP 404")
    void returnsNotFoundWhenDeletingAnUnknownBook() throws Exception {
        when(bookService.deleteBook(BOOK_ID)).thenReturn(false);

        mvc.perform(delete(BOOKS_PATH + "/{id}", BOOK_ID)).andExpect(status().isNotFound());
    }
}
