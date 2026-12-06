package com.gonco.dev.basic_book_rest_api_java.repository;

import com.gonco.dev.basic_book_rest_api_java.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BooksRepository extends JpaRepository<Book, Integer> {
}
