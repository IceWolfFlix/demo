package com.example.demo;

import com.example.demo.repository.BookRepository;
import com.example.demo.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Starts the whole app on a test port and auto-configures MockMvc
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RestAPITest {

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper om;

    @Autowired
    UserRepository repo;

    @Autowired
    BookRepository bookRepo;

    @Order(1)
    @Test
    @DisplayName("Register 2 User and 4 Book")
    void registerSuccess() throws Exception {
        var user1 = om.createObjectNode()
                .put("name", "Alice")
                .put("email", "alice@test.io");

        mvc.perform(post("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(user1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.email").value("alice@test.io"));

        var user2 = om.createObjectNode()
                .put("name", "Bob")
                .put("email", "bob@test.io");

        mvc.perform(post("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(user2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("2"))
                .andExpect(jsonPath("$.email").value("bob@test.io"));

        var book1 = om.createObjectNode()
                .put("isbn", "1199235")
                .put("title", "Riser")
                .put("author", "Luffy");

        mvc.perform(post("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.isbn").value("1199235"));

        var book2 = om.createObjectNode()
                .put("isbn", "1199237")
                .put("title", "Ace")
                .put("author", "Acer");

        mvc.perform(post("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("2"))
                .andExpect(jsonPath("$.isbn").value("1199237"));

        // Same title and author but different ISBN
        var book3 = om.createObjectNode()
                .put("isbn", "1199239")
                .put("title", "Ace")
                .put("author", "Acer");

        mvc.perform(post("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book3)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("3"))
                .andExpect(jsonPath("$.isbn").value("1199239"));

        // Same title, author and ISBN
        var book4 = om.createObjectNode()
                .put("isbn", "1199239")
                .put("title", "Ace")
                .put("author", "Acer");

        mvc.perform(post("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book4)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("4"))
                .andExpect(jsonPath("$.isbn").value("1199239"));
    }

    @Order(2)
    @Test
    @DisplayName("POST /api/user -> Test Invalid Cases")
    void testRegisterUserInvalidCase() throws Exception {
        // Invalid Email Format
        var case1 = om.createObjectNode()
                .put("name", "Bob")
                .put("email", "bobtest.io");

        mvc.perform(post("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(case1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors[0].field").value("email"))
                .andExpect(jsonPath("$.errors[0].message").value("Invalid email format"));

        // Name is blank
        var case2 = om.createObjectNode()
                .put("name", "")
                .put("email", "bob@test.io");

        mvc.perform(post("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(case2)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors[0].field").value("name"))
                .andExpect(jsonPath("$.errors[0].message").value("Name is required"));

        // Name and email are blank
        var case3 = om.createObjectNode()
                .put("name", "")
                .put("email", "");

        mvc.perform(post("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(case3)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isArray());

        // Email already exists
        var case4 = om.createObjectNode()
                .put("name", "Alice 2")
                .put("email", "alice@test.io");

        mvc.perform(post("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(case4)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[0].field").value("email"))
                .andExpect(jsonPath("$.errors[0].message").value("Email already exists"));
    }

    @Order(3)
    @Test
    @DisplayName("POST /api/book -> Test Invalid Cases")
    void testRegisterBookInvalidCase() throws Exception {
        // Same ISBN but different Title or Author
        var book1 = om.createObjectNode()
                .put("isbn", "1199235")
                .put("title", "Riser2")
                .put("author", "Luffy");

        mvc.perform(post("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book1)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[0].field").value("title"))
                .andExpect(jsonPath("$.errors[0].message").value("Title does not match existing ISBN record"));

        // Same ISBN but different Title or Author
        var book2 = om.createObjectNode()
                .put("isbn", "1199235")
                .put("title", "Riser")
                .put("author", "Luffy2");

        mvc.perform(post("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book2)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[0].field").value("author"))
                .andExpect(jsonPath("$.errors[0].message").value("Author does not match existing ISBN record"));

        // Title, author and ISBN are blank
        var book3 = om.createObjectNode()
                .put("isbn", "")
                .put("title", "")
                .put("author", "");

        mvc.perform(post("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book3)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isArray());

        // ISBN not blank but author and title are blank
        var book4 = om.createObjectNode()
                .put("isbn", "1199245")
                .put("title", "")
                .put("author", "");

        mvc.perform(post("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book4)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isArray());

        // ISBN is exist but author and title are blank
        var book5 = om.createObjectNode()
                .put("isbn", "1199235")
                .put("title", "")
                .put("author", "");

        mvc.perform(post("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book5)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isArray());

        // ISBN is blank
        var book6 = om.createObjectNode()
                .put("isbn", "")
                .put("title", "Test")
                .put("author", "Test");

        mvc.perform(post("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book6)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors[0].field").value("isbn"))
                .andExpect(jsonPath("$.errors[0].message").value("ISBN number is required"));

        // Title is blank
        var book7 = om.createObjectNode()
                .put("isbn", "1199245")
                .put("title", "")
                .put("author", "Test");

        mvc.perform(post("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book7)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors[0].field").value("title"))
                .andExpect(jsonPath("$.errors[0].message").value("Title is required"));

        // Author is blank
        var book8 = om.createObjectNode()
                .put("isbn", "1199245")
                .put("title", "Test")
                .put("author", "");

        mvc.perform(post("/api/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book8)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors[0].field").value("author"))
                .andExpect(jsonPath("$.errors[0].message").value("Author is required"));
    }

    @Order(4)
    @Test
    @DisplayName("GET /api/user")
    void listUsers() throws Exception {
        mvc.perform(get("/api/user").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[?(@.name=='Alice 2')]").doesNotExist())
                .andExpect(jsonPath("$[?(@.email=='bob@test.io')]").exists())
                .andExpect(jsonPath("$[?(@.email=='alice@test.io')]").exists());

        mvc.perform(get("/api/user/2").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("2"))
                .andExpect(jsonPath("$.email").value("bob@test.io"));

        // Test with user not exist
        mvc.perform(get("/api/user/3").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));

        // Get User2 borrow book history
        mvc.perform(get("/api/user/book/2").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Order(5)
    @Test
    @DisplayName("GET /api/book")
    void listBooks() throws Exception {
        mvc.perform(get("/api/book").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[?(@.isbn=='1199235')]").exists())
                .andExpect(jsonPath("$[?(@.isbn=='1199237')]").exists())
                .andExpect(jsonPath("$[?(@.isbn=='1199239')]").exists())
                .andExpect(jsonPath("$[?(@.id=='4')]").exists());

        mvc.perform(get("/api/book/2").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("2"))
                .andExpect(jsonPath("$.isbn").value("1199237"));

        // Test with book not exist
        mvc.perform(get("/api/book/5").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Book not found"));

        // Get book2 borrow book history
        mvc.perform(get("/api/book/book/2").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Order(6)
    @Test
    @DisplayName("PUT /api/user/{id}")
    void editUser() throws Exception {
        // Test update to exist email
        var user1 = om.createObjectNode()
                .put("name", "Alice")
                .put("email", "bob@test.io");

        mvc.perform(put("/api/user/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(user1)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email already exists: bob@test.io"));

        var user2 = om.createObjectNode()
                .put("name", "Alice2")
                .put("email", "alice2@test.io");

        mvc.perform(put("/api/user/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(user2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.name").value("Alice2"))
                .andExpect(jsonPath("$.email").value("alice2@test.io"));

        var user3 = om.createObjectNode()
                .put("name", "Alice")
                .put("email", "alice@test.io");

        mvc.perform(put("/api/user/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(user3)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.email").value("alice@test.io"));
    }

    @Order(7)
    @Test
    @DisplayName("PUT /api/book/{id}")
    void editBook() throws Exception {
        // Test update to exist ISBN but different author
        var book1 = om.createObjectNode()
                .put("isbn", "1199239")
                .put("title", "Ace")
                .put("author", "Acer2");

        mvc.perform(put("/api/book/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book1)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[0].field").value("author"))
                .andExpect(jsonPath("$.errors[0].message").value("Author does not match existing ISBN record"));

        var book2 = om.createObjectNode()
                .put("isbn", "1199239")
                .put("title", "Ace")
                .put("author", "Acer");

        mvc.perform(put("/api/book/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.isbn").value("1199239"));

        var book3 = om.createObjectNode()
                .put("isbn", "1199235")
                .put("title", "Riser")
                .put("author", "Luffy");

        mvc.perform(put("/api/book/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book3)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.isbn").value("1199235"));

        // update all 1199239 title and author
        var book4 = om.createObjectNode()
                .put("isbn", "1199239")
                .put("title", "Aceee")
                .put("author", "Aceeer");

        mvc.perform(put("/api/book/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book4)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("4"))
                .andExpect(jsonPath("$.isbn").value("1199239"))
                .andExpect(jsonPath("$.title").value("Aceee"))
                .andExpect(jsonPath("$.author").value("Aceeer"));

        mvc.perform(get("/api/book").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[?(@.isbn=='1199239')][?(@.title=='Ace')][?(@.author=='Acer')]").doesNotExist());

        var book5 = om.createObjectNode()
                .put("isbn", "1199239")
                .put("title", "Ace")
                .put("author", "Acer");

        mvc.perform(put("/api/book/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book5)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("4"))
                .andExpect(jsonPath("$.isbn").value("1199239"))
                .andExpect(jsonPath("$.title").value("Ace"))
                .andExpect(jsonPath("$.author").value("Acer"));

        mvc.perform(get("/api/book").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[?(@.isbn=='1199239')][?(@.title=='Aceee')][?(@.author=='Aceeer')]").doesNotExist());
    }

    @Order(8)
    @Test
    @DisplayName("PUT /api/book/borrow/{id}")
    void borrowBook() throws Exception {
        var book1 = om.createObjectNode()
                .put("userEmail", "alice@test.io");

        mvc.perform(put("/api/book/borrow/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.holder.id").value("1"))
                .andExpect(jsonPath("$.holder.email").value("alice@test.io"));

        var book2 = om.createObjectNode()
                .put("userId", "1")
                .put("userEmail", "");

        mvc.perform(put("/api/book/borrow/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.holder.id").value("1"))
                .andExpect(jsonPath("$.holder.email").value("alice@test.io"));

        var book3 = om.createObjectNode()
                .put("userId", "2")
                .put("userEmail", "");

        mvc.perform(put("/api/book/borrow/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book3)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.holder.id").value("2"))
                .andExpect(jsonPath("$.holder.email").value("bob@test.io"));

        mvc.perform(get("/api/book/borrowed")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        mvc.perform(get("/api/book/borrowed/user/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mvc.perform(get("/api/book/returned")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

    }

    @Order(9)
    @Test
    @DisplayName("PUT /api/book/borrow/{id} -> Test Invalid Cases")
    void borrowBook_invalid() throws Exception {
        // provide either only one of userId or userEmail
        var book1 = om.createObjectNode()
                .put("userId", "1")
                .put("userEmail", "alice@test.io");

        mvc.perform(put("/api/book/borrow/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book1)))
                .andExpect(status().isBadRequest());

        var book2 = om.createObjectNode()
                .put("userId", "")
                .put("userEmail", "");

        mvc.perform(put("/api/book/borrow/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book2)))
                .andExpect(status().isBadRequest());

        // User not found
        var book3 = om.createObjectNode()
                .put("userId", "")
                .put("userEmail", "alice2@test.io");

        mvc.perform(put("/api/book/borrow/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book3)))
                .andExpect(status().isNotFound());

        // Borrowed book
        var book4 = om.createObjectNode()
                .put("userId", "")
                .put("userEmail", "alice@test.io");

        mvc.perform(put("/api/book/borrow/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book4)))
                .andExpect(status().isConflict());

        mvc.perform(get("/api/book/borrowed")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        mvc.perform(get("/api/book/returned")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

    }

    @Order(10)
    @Test
    @DisplayName("PUT /api/book/borrow/edit/{id} -> Test Invalid Cases")
    void editBorrowedBook_invalid() throws Exception {
        // provide either only one of userId or userEmail
        var book1 = om.createObjectNode()
                .put("userId", "1")
                .put("userEmail", "bob@test.io");


        mvc.perform(put("/api/book/borrow/edit/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book1)))
                .andExpect(status().isBadRequest());

        var book2 = om.createObjectNode()
                .put("userId", "")
                .put("userEmail", "");


        mvc.perform(put("/api/book/borrow/edit/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book2)))
                .andExpect(status().isBadRequest());

        // User not found
        var book3 = om.createObjectNode()
                .put("userId", "")
                .put("userEmail", "alice2@test.io");

        mvc.perform(put("/api/book/borrow/edit/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book3)))
                .andExpect(status().isNotFound());
    }

    @Order(11)
    @Test
    @DisplayName("PUT /api/book/borrow/edit/{id}")
    void editBorrowedBook() throws Exception {
        // provide either only one of userId or userEmail
        var book1 = om.createObjectNode()
                .put("userEmail", "bob@test.io");

        mvc.perform(put("/api/book/borrow/edit/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.holder.id").value("2"))
                .andExpect(jsonPath("$.holder.email").value("bob@test.io"));

        mvc.perform(get("/api/book/borrowed")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        mvc.perform(get("/api/book/borrowed/user/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(get("/api/book/borrowed/user/2")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mvc.perform(get("/api/book/returned")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

    }

    @Order(12)
    @Test
    @DisplayName("PUT /api/book/return/{id} -> Test Invalid Cases")
    void returnBook_invalid() throws Exception {
        // provide either only one of userId or userEmail
        var book1 = om.createObjectNode()
                .put("userEmail", "bob@test.io");

        mvc.perform(put("/api/book/return/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book1)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[0].field").value("book"))
                .andExpect(jsonPath("$.errors[0].message").value("Book already returned"));

        mvc.perform(put("/api/book/return/6")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book1)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Book not found"));

        // Return with wrong holder info
        var book2 = om.createObjectNode()
                .put("userId", "1");

        mvc.perform(put("/api/book/return/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book2)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[0].field").value("book"))
                .andExpect(jsonPath("$.errors[0].message").value("Book holder not match"));

    }

    @Order(13)
    @Test
    @DisplayName("PUT /api/book/return/{id}")
    void returnBook() throws Exception {
        // provide either only one of userId or userEmail
        var book1 = om.createObjectNode()
                .put("userEmail", "bob@test.io");

        mvc.perform(put("/api/book/return/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(book1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.holder").isEmpty());

        mvc.perform(get("/api/book/borrowed/user/2")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Order(14)
    @Test
    @DisplayName("PUT /api/book/return/undo/{id} -> Test Invalid Cases")
    void undoReturnBook_invalid() throws Exception {

        mvc.perform(put("/api/book/return/undo/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Book never borrowed"));

        mvc.perform(put("/api/book/return/undo/6")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Book not found"));

        mvc.perform(put("/api/book/return/undo/4")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[0].field").value("book"))
                .andExpect(jsonPath("$.errors[0].message").value("Book not yet returned"));

    }

    @Order(15)
    @Test
    @DisplayName("PUT /api/book/return/undo/{id}")
    void undoReturnBook() throws Exception {

        mvc.perform(put("/api/book/return/undo/2")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.holder.id").value("2"))
                .andExpect(jsonPath("$.holder.email").value("bob@test.io"));

        mvc.perform(get("/api/book/borrowed")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        mvc.perform(get("/api/book/borrowed/user/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(get("/api/book/borrowed/user/2")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mvc.perform(get("/api/book/returned")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

    }

}