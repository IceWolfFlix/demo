package com.example.demo.repository;

import com.example.demo.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByIsbn(String isbn);

    Optional<Book> findFirstByIsbnAndIdNot(String isbn, Long id);

    List<Book> findByHolderIdIsNotNull();

    List<Book> findByHolderId(Long id);

    List<Book> findByHolderIdIsNull();
    @Modifying
    @Query("UPDATE Book b SET b.title = :title, b.author = :author WHERE b.isbn = :isbn")
    int updateAllTitlesAuthorsByIsbn(@Param("title") String title, @Param("author") String author, @Param("isbn") String isbn);
}