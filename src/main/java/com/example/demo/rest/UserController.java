package com.example.demo.rest;


import com.example.demo.dto.CreateUpdateUserRequest;
import com.example.demo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Users", description = "User operations")
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Create a new User")
    @ApiResponse(responseCode = "201", description = "User created")
    @ApiResponse(responseCode = "400", description = "Name or Email is blank, or Invalid email format")
    @ApiResponse(responseCode = "409", description = "Email already exists")
    @PostMapping
    public ResponseEntity<?> createUser(@Valid @RequestBody CreateUpdateUserRequest req) {
        return userService.create(req);
    }

    @Operation(summary = "Edit User by ID")
    @ApiResponse(responseCode = "200", description = "Successful Edit User")
    @ApiResponse(responseCode = "400", description = "Name or Email is blank, or Invalid email format")
    @ApiResponse(responseCode = "404", description = "User not found")
    @ApiResponse(responseCode = "409", description = "Email already exists")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(
            @Parameter(description = "User ID", example = "1")
            @PathVariable Long id, @Valid @RequestBody CreateUpdateUserRequest req) {
        return userService.update(id, req);
    }

    @Operation(summary = "List all Users")
    @ApiResponse(responseCode = "200", description = "Successful view the User list")
    @GetMapping
    public ResponseEntity<?> listAll() {
        return userService.listAll();
    }

    @Operation(summary = "Get User by ID")
    @ApiResponse(responseCode = "200", description = "Successful view User")
    @ApiResponse(responseCode = "404", description = "User not found")
    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(
            @Parameter(description = "User ID", example = "1")
            @PathVariable Long id) {
        return userService.findUser(id);
    }

    @Operation(summary = "List all Book Transaction records by User ID")
    @ApiResponse(responseCode = "200", description = "Successful view the Book Transaction list by User ID")
    @GetMapping("/book/{id}")
    public ResponseEntity<?> listBookTrx(
            @Parameter(description = "User ID", example = "1")
            @PathVariable Long id) {
        return userService.listBookTrx(id);
    }
}