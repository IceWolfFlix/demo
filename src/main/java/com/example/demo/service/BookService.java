package com.example.demo.service;

import com.example.demo.advice.MultipleFieldConflictException;
import com.example.demo.dto.BorrowReturnBookRequest;
import com.example.demo.dto.CreateUpdateBookRequest;
import com.example.demo.dto.FieldErrorDetail;
import com.example.demo.entity.Book;
import com.example.demo.entity.BookTrx;
import com.example.demo.entity.User;
import com.example.demo.repository.BookRepository;
import com.example.demo.repository.BookTrxRepository;
import com.example.demo.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    private static final String BORROW = "borrow";
    private static final String RETURN = "return";
    private static final String UPDATE = "update";
    private static final String UNRETURNED = "rollback";

    private final BookRepository repo;
    private final UserRepository userRepo;
    private final BookTrxRepository bookTrxRepo;

    public BookService(BookRepository repo, UserRepository userRepo, UserRepository userRepo1, BookTrxRepository bookTrxRepo) {
        this.repo = repo;
        this.userRepo = userRepo1;
        this.bookTrxRepo = bookTrxRepo;
    }

    public ResponseEntity<?> findBook(Long id) {
        Book book = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(book);
    }

    public ResponseEntity<?> listAll() {
        List<Book> books = repo.findAll();

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(books);
    }

    public ResponseEntity<?> listAllBorrowed() {
        List<Book> books = repo.findByHolderIdIsNotNull();

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(books);
    }

    public ResponseEntity<?> listUserAllBorrowed(Long id) {
        List<Book> books = repo.findByHolderId(id);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(books);
    }

    public ResponseEntity<?> listAllReturned() {
        List<Book> books = repo.findByHolderIdIsNull();

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(books);
    }

    public ResponseEntity<?> listBookTrx(Long id) {
        List<BookTrx> bookTrx = bookTrxRepo.findByBookIdOrderByCreatedDateDesc(id);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(bookTrx);
    }

    @Transactional
    public ResponseEntity<?> create(CreateUpdateBookRequest req) {
        Optional<Book> exist = repo.findByIsbn(req.isbn());

        if (exist.isPresent()) {
            List<FieldErrorDetail> errors = new ArrayList<>();

            if (!exist.get().getAuthor().equalsIgnoreCase(req.author())) {
                errors.add(new FieldErrorDetail("author", "Author does not match existing ISBN record"));
            }
            if (!exist.get().getTitle().equalsIgnoreCase(req.title())) {
                errors.add(new FieldErrorDetail("title", "Title does not match existing ISBN record"));
            }

            if (!errors.isEmpty()) {
                throw new MultipleFieldConflictException(errors);
            }
        }

        Book book = new Book(req.isbn(), req.title(), req.author());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(repo.save(book));
    }

    @Transactional
    public ResponseEntity<?> update(Long id, CreateUpdateBookRequest req) {
        Book book = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));

        Optional<Book> exist = repo.findFirstByIsbnAndIdNot(req.isbn(), id);

        // Same ISBN mean update all title and author
        if (book.getIsbn().equals(req.isbn())) {
            int updateAll = repo.updateAllTitlesAuthorsByIsbn(req.title(), req.author(), req.isbn());

            if (updateAll > 0) {
                book.setIsbn(req.isbn());
                book.setAuthor(req.author());
                book.setTitle(req.title());

                return ResponseEntity
                        .status(HttpStatus.OK)
                        .body(book);
            } else {
                return ResponseEntity
                        .status(HttpStatus.BAD_GATEWAY)
                        .body(book);
            }
        }

        if (exist.isPresent()) {
            List<FieldErrorDetail> errors = new ArrayList<>();

            if (!exist.get().getAuthor().equalsIgnoreCase(req.author())) {
                errors.add(new FieldErrorDetail("author", "Author does not match existing ISBN record"));
            }
            if (!exist.get().getTitle().equalsIgnoreCase(req.title())) {
                errors.add(new FieldErrorDetail("title", "Title does not match existing ISBN record"));
            }

            if (!errors.isEmpty()) {
                throw new MultipleFieldConflictException(errors);
            }
        }

        book.setIsbn(req.isbn());
        book.setAuthor(req.author());
        book.setTitle(req.title());

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(repo.save(book));
    }

    @Transactional
    public ResponseEntity<?> borrowBook(Long id, BorrowReturnBookRequest req) {
        return borrowBook(id, req, false);
    }

    @Transactional
    public ResponseEntity<?> borrowBook(Long id, BorrowReturnBookRequest req, boolean isEdit) {
        Book book = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));

        List<FieldErrorDetail> errors = new ArrayList<>();

        if (book.getHolder() != null && !isEdit) {
            errors.add(new FieldErrorDetail("book", "Book already borrowed"));

            throw new MultipleFieldConflictException(errors);
        }

        User holder = userRepo.findByIdOrEmail(req.userId(), req.userEmail())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        return borrowBookHolder(book, errors, holder, isEdit);
    }

    @Transactional
    public ResponseEntity<?> returnBook(Long id, BorrowReturnBookRequest req) {
        Book book = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));

        List<FieldErrorDetail> errors = new ArrayList<>();

        if (book.getHolder() == null) {
            errors.add(new FieldErrorDetail("book", "Book already returned"));

            throw new MultipleFieldConflictException(errors);
        } else {

            User holder = userRepo.findByIdOrEmail(req.userId(), req.userEmail())
                    .orElseThrow(() -> new EntityNotFoundException("User not found"));

            return checkReturnBookHolder(book, errors, holder);
        }
    }

    @Transactional
    public ResponseEntity<?> undoReturnBook(Long id) {
        Book book = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));

        List<FieldErrorDetail> errors = new ArrayList<>();

        if (book.getHolder() != null) {
            errors.add(new FieldErrorDetail("book", "Book not yet returned"));

            throw new MultipleFieldConflictException(errors);
        }

        BookTrx bookTrx = bookTrxRepo.findFirstByBookIdAndTrxTypeInOrderByCreatedDateDesc(id, List.of(BORROW, UPDATE))
                .orElseThrow(() -> new EntityNotFoundException("Book never borrowed"));

        book.setHolder(bookTrx.getUser());
        book.setBorrowDate(bookTrx.getCreatedDate());
        book.setReturnDate(null);

        return addToBookTrx(book, bookTrx.getUser(), UNRETURNED);
    }

    private ResponseEntity<?> borrowBookHolder(Book book, List<FieldErrorDetail> errors, User holder, boolean isEdit) {
        book.setHolder(holder);
        book.setBorrowDate(LocalDateTime.now());
        book.setReturnDate(null);
        return addToBookTrx(book, holder, isEdit ? UPDATE : BORROW);
    }

    private ResponseEntity<?> checkReturnBookHolder(Book book, List<FieldErrorDetail> errors, User holder) {
        if (book.getHolder().equals(holder)) {
            book.setHolder(null);
            book.setReturnDate(LocalDateTime.now());
            return addToBookTrx(book, holder, RETURN);
        } else {
            errors.add(new FieldErrorDetail("book", "Book holder not match"));

            throw new MultipleFieldConflictException(errors);
        }
    }

    private ResponseEntity<?> addToBookTrx(Book book, User holder, String trxType) {
        Book updatedBook = repo.save(book);

        BookTrx trx = new BookTrx();
        trx.setBook(updatedBook);
        trx.setUser(holder);
        trx.setTrxType(trxType);
        bookTrxRepo.save(trx);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(updatedBook);
    }
}
