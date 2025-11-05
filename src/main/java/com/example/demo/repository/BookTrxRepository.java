package com.example.demo.repository;

import com.example.demo.entity.BookTrx;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookTrxRepository extends JpaRepository<BookTrx, Long> {

    List<BookTrx> findByBookIdOrderByCreatedDateDesc(Long bookId);

    List<BookTrx> findByUserIdOrderByCreatedDateDesc(Long userId);

    Optional<BookTrx> findFirstByBookIdAndTrxTypeInOrderByCreatedDateDesc(Long bookId, List<String> txTypes);

}