package com.example.demo.rest;

import com.example.demo.dto.BorrowReturnBookRequest;
import com.example.demo.dto.CreateUpdateBookRequest;
import com.example.demo.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Books", description = "Book operations")
@RestController
@RequestMapping("/api/book")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @Operation(summary = "Create a new Book")
    @ApiResponse(responseCode = "201", description = "Book created")
    @ApiResponse(responseCode = "400", description = "ISBN number, Title or Author is blank")
    @ApiResponse(responseCode = "409", description = "Title or Author does not match existing ISBN record")
    @PostMapping
    public ResponseEntity<?> createBook(@Valid @RequestBody CreateUpdateBookRequest req) {
        return bookService.create(req);
    }

    @Operation(summary = "Edit Book by ID")
    @ApiResponse(responseCode = "200", description = "Successful Edit Book")
    @ApiResponse(responseCode = "400", description = "ISBN number, Title or Author is blank")
    @ApiResponse(responseCode = "404", description = "Book not found")
    @ApiResponse(responseCode = "409", description = "Title or Author does not match existing ISBN record")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBook(
            @Parameter(description = "Book ID", example = "1")
            @PathVariable Long id, @Valid @RequestBody CreateUpdateBookRequest req) {
        return bookService.update(id, req);
    }

    @Operation(summary = "Get Book by ID")
    @ApiResponse(responseCode = "200", description = "Successful view Book")
    @ApiResponse(responseCode = "404", description = "Book not found")
    @GetMapping("/{id}")
    public ResponseEntity<?> getBook(
            @Parameter(description = "Book ID", example = "1")
            @PathVariable Long id) {
        return bookService.findBook(id);
    }

    @Operation(summary = "List all Book Transaction records by Book ID")
    @ApiResponse(responseCode = "200", description = "Successful view the Book Transaction list by Book ID")
    @GetMapping("/book/{id}")
    public ResponseEntity<?> listBookTrx(
            @Parameter(description = "Book ID", example = "1")
            @PathVariable Long id) {
        return bookService.listBookTrx(id);
    }

    @Operation(summary = "List all Books")
    @ApiResponse(responseCode = "200", description = "Successful view the Book list")
    @GetMapping
    public ResponseEntity<?> listAll() {
        return bookService.listAll();
    }

    @Operation(summary = "List all Borrowed Books")
    @ApiResponse(responseCode = "200", description = "Successful view the Borrowed Book list")
    @GetMapping("/borrowed")
    public ResponseEntity<?> listAllBorrowed() {
        return bookService.listAllBorrowed();
    }

    @Operation(summary = "List all Borrowed Books by User ID")
    @ApiResponse(responseCode = "200", description = "Successful view the Borrowed Book list by User ID")
    @GetMapping("/borrowed/user/{id}")
    public ResponseEntity<?> listUserAllBorrowed(
            @Parameter(description = "User ID", example = "1")
            @PathVariable Long id) {
        return bookService.listUserAllBorrowed(id);
    }

    @Operation(summary = "List all Returned Books")
    @ApiResponse(responseCode = "200", description = "Successful view the Returned Book list")
    @GetMapping("/returned")
    public ResponseEntity<?> listAllReturned() {
        return bookService.listAllReturned();
    }

    @Operation(summary = "Borrow Book to User")
    @ApiResponse(responseCode = "200", description = "Successful Borrowed Book to User")
    @ApiResponse(responseCode = "400", description = "Provide either one of User ID or User Email")
    @ApiResponse(responseCode = "404", description = "User or Book not found")
    @ApiResponse(responseCode = "409", description = "Book already borrowed")
    @PutMapping("/borrow/{id}")
    public ResponseEntity<?> borrowBook(
            @Parameter(description = "Book ID", example = "1")
            @PathVariable Long id, @Valid @RequestBody BorrowReturnBookRequest req) {
        return bookService.borrowBook(id, req);
    }

    @Operation(summary = "Change Borrowed Book Holder")
    @PutMapping("/borrow/edit/{id}")
    @ApiResponse(responseCode = "200", description = "Successful changed Book Holder")
    @ApiResponse(responseCode = "400", description = "Provide either one of User ID or User Email")
    @ApiResponse(responseCode = "404", description = "User or Book not found")
    public ResponseEntity<?> editBorrowedBook(
            @Parameter(description = "Book ID", example = "1")
            @PathVariable Long id, @Valid @RequestBody BorrowReturnBookRequest req) {
        return bookService.borrowBook(id, req, true);
    }

    @Operation(summary = "Return Book from User")
    @PutMapping("/return/{id}")
    @ApiResponse(responseCode = "200", description = "Successful Returned Book from User")
    @ApiResponse(responseCode = "400", description = "Provide either one of User ID or User Email")
    @ApiResponse(responseCode = "404", description = "User or Book not found")
    @ApiResponse(responseCode = "409", description = "Book already returned or Book holder not match")
    public ResponseEntity<?> returnBook(
            @Parameter(description = "Book ID", example = "1")
            @PathVariable Long id, @Valid @RequestBody BorrowReturnBookRequest req) {
        return bookService.returnBook(id, req);
    }

    @Operation(summary = "Undo Return Book from User")
    @PutMapping("/return/undo/{id}")
    @ApiResponse(responseCode = "200", description = "Successful rollback Returned Book to last Borrowed Book record")
    @ApiResponse(responseCode = "404", description = "User or Book not found, or Book never borrowed")
    @ApiResponse(responseCode = "409", description = "Book not yet returned")
    public ResponseEntity<?> undoReturnBook(
            @Parameter(description = "Book ID", example = "1")
            @PathVariable Long id) {
        return bookService.undoReturnBook(id);
    }
}
