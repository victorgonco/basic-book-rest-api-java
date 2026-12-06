package com.gonco.dev.basic_book_rest_api_java.component;

import com.gonco.dev.basic_book_rest_api_java.BasicBookRestApiJavaApplication;
import com.gonco.dev.basic_book_rest_api_java.model.Book;
import com.gonco.dev.basic_book_rest_api_java.repository.BooksRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockServletContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.GenericWebApplicationContext;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BooksApiComponentTest {

    private static final String BOOKS_PATH = "/api/books";
    private static final int BOOK_ID = 42;

    private ConfigurableApplicationContext context;
    private MockMvc mvc;
    private BooksRepository repository;

    @BeforeAll
    void startSpring() {
        repository = mock(BooksRepository.class);
        var webContext = new GenericWebApplicationContext(new MockServletContext());
        webContext.registerBean(BooksRepository.class, () -> repository);

        // SpringExtension in Spring Framework 7.1 requires JUnit 6. Start Boot directly on JUnit 5.
        context = new SpringApplicationBuilder(BasicBookRestApiJavaApplication.class)
                .web(WebApplicationType.SERVLET)
                .contextFactory(webApplicationType -> webContext)
                .run("--spring.autoconfigure.exclude=org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration");
        mvc = MockMvcBuilders.webAppContextSetup(webContext).build();
    }

    @BeforeEach
    void resetRepository() {
        reset(repository);
    }

    @AfterAll
    void stopSpring() {
        if (context != null) {
            context.close();
        }
    }

    @Test
    @DisplayName("createABook :: Should create a book When the request is valid Then return the ID assigned by the repository")
    void postsABookAndReturnsTheIdAssignedByTheRepository() throws Exception {
        when(repository.save(any(Book.class))).thenReturn(storedBook());

        mvc.perform(post(BOOKS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Dune","author":"Frank Herbert","yearPublished":1965}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(BOOK_ID))
                .andExpect(jsonPath("$.title").value("Dune"))
                .andExpect(jsonPath("$.author").value("Frank Herbert"))
                .andExpect(jsonPath("$.yearPublished").value(1965));

        var captor = ArgumentCaptor.forClass(Book.class);
        verify(repository).save(captor.capture());
        Book inserted = captor.getValue();

        assertAll(
                () -> assertNull(inserted.id),
                () -> assertEquals("Dune", inserted.getTitle()),
                () -> assertEquals("Frank Herbert", inserted.getAuthor()),
                () -> assertEquals(1965, inserted.getYearPublished())
        );
    }

    @Test
    @DisplayName("createABook :: Should reject a book When the publication year is negative Then leave the repository untouched")
    void rejectsAnInvalidBookBeforeReachingTheRepository() throws Exception {
        mvc.perform(post(BOOKS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Dune","author":"Frank Herbert","yearPublished":-1}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("getBooks :: Should list books When the repository contains records Then return their IDs and titles")
    void listsBooksFromTheRepository() throws Exception {
        when(repository.findAll()).thenReturn(List.of(storedBook()));

        mvc.perform(get(BOOKS_PATH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(BOOK_ID))
                .andExpect(jsonPath("$[0].title").value("Dune"));
    }

    @Test
    @DisplayName("getBookById :: Should find a book When its ID exists Then return it with HTTP 200")
    void getsABookByIdFromTheRepository() throws Exception {
        when(repository.findById(BOOK_ID)).thenReturn(Optional.of(storedBook()));

        mvc.perform(get(BOOKS_PATH + "/{id}", BOOK_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(BOOK_ID))
                .andExpect(jsonPath("$.title").value("Dune"));
    }

    @Test
    @DisplayName("getBookById :: Should handle a missing book When the ID is unknown Then return HTTP 404")
    void returnsNotFoundForAnUnknownBook() throws Exception {
        when(repository.findById(BOOK_ID)).thenReturn(Optional.empty());

        mvc.perform(get(BOOKS_PATH + "/{id}", BOOK_ID))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("updateABook :: Should update title and author When the route ID exists Then preserve the publication year")
    void updatesTheBookUsingTheIdFromThePathAndPreservesItsPublicationYear() throws Exception {
        Book existing = storedBook();
        when(repository.findById(BOOK_ID)).thenReturn(Optional.of(existing));

        mvc.perform(put(BOOKS_PATH + "/{id}", BOOK_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Dune: Revised Edition","author":"F. Herbert","yearPublished":2000}
                                """))
                .andExpect(status().isNoContent());

        var captor = ArgumentCaptor.forClass(Book.class);
        verify(repository).save(captor.capture());
        Book updated = captor.getValue();

        assertAll(
                () -> assertSame(existing, updated),
                () -> assertEquals(BOOK_ID, updated.getId()),
                () -> assertEquals("Dune: Revised Edition", updated.getTitle()),
                () -> assertEquals("F. Herbert", updated.getAuthor()),
                () -> assertEquals(1965, updated.getYearPublished())
        );
    }

    @Test
    @DisplayName("deleteABook :: Should delete a book When the route ID exists Then pass the retrieved entity to the repository")
    void deletesTheBookResolvedFromThePath() throws Exception {
        Book existing = storedBook();
        when(repository.findById(BOOK_ID)).thenReturn(Optional.of(existing));

        mvc.perform(delete(BOOKS_PATH + "/{id}", BOOK_ID))
                .andExpect(status().isNoContent());

        var captor = ArgumentCaptor.forClass(Book.class);
        verify(repository).delete(captor.capture());
        assertSame(existing, captor.getValue());
    }

    private static Book storedBook() {
        Book book = new Book();
        book.setId(BOOK_ID);
        book.setTitle("Dune");
        book.setAuthor("Frank Herbert");
        book.setYearPublished(1965);
        return book;
    }
}
