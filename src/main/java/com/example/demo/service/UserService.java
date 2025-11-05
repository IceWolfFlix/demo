package com.example.demo.service;

import com.example.demo.advice.EmailAlreadyExistsException;
import com.example.demo.dto.CreateUpdateUserRequest;
import com.example.demo.entity.BookTrx;
import com.example.demo.entity.User;
import com.example.demo.repository.BookTrxRepository;
import com.example.demo.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository repo;
    private final BookTrxRepository bookTrxRepo;

    public UserService(UserRepository repo, BookTrxRepository bookTrxRepo) {
        this.repo = repo;
        this.bookTrxRepo = bookTrxRepo;
    }

    public ResponseEntity<?> findUser(Long id) {
        User user = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(user);
    }

    @Transactional
    public ResponseEntity<?> create(CreateUpdateUserRequest req) {
        if (repo.existsByEmail(req.email())) {
            throw new EmailAlreadyExistsException(req.email());
        }

        User user = new User(req.name(), req.email());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(repo.save(user));
    }

    @Transactional
    public ResponseEntity<?> update(Long id, CreateUpdateUserRequest req) {
        User user = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (!user.getEmail().equalsIgnoreCase(req.email())
                && repo.existsByEmailIgnoreCaseAndIdNot(req.email(), id)) {
            throw new EmailAlreadyExistsException(req.email());
        }

        user.setName(req.name());
        user.setEmail(req.email());

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(repo.save(user));
    }

    public ResponseEntity<?> listAll() {
        List<User> users = repo.findAll();

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(users);
    }

    public ResponseEntity<?> listBookTrx(Long id) {
        List<BookTrx> bookTrx = bookTrxRepo.findByUserIdOrderByCreatedDateDesc(id);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(bookTrx);
    }
}
