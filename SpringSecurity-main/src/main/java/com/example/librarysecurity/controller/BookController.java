package com.example.librarysecurity.controller;

import com.example.librarysecurity.model.Book;
import com.example.librarysecurity.model.Reservation;
import com.example.librarysecurity.service.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // Public endpoints
    @GetMapping("/books/public")
    @ResponseBody
    public List<Book> publicBooks() {
        return bookService.publicCatalog();
    }

    // Student access
    @GetMapping("/books")
    public String allBooks(Model model, Authentication auth) {
        model.addAttribute("books", bookService.all());
        model.addAttribute("username", auth.getName());
        return "books";
    }

    @GetMapping("/books/{id}")
    public String book(@PathVariable Long id, Model model) {
        Book b = bookService.findById(id);
        if (b == null) {
            model.addAttribute("error", "Book not found");
            return "book-detail";
        }
        model.addAttribute("book", b);
        return "book-detail";
    }

    @PostMapping("/books/{id}/reserve")
    public ResponseEntity<Reservation> reserve(@PathVariable Long id, Authentication auth) {
        Reservation r = bookService.reserve(id, auth.getName());
        return ResponseEntity.ok(r);
    }

    // Librarian access
    @PostMapping("/books")
    @ResponseBody
    public Book add(@RequestBody Book b) {
        return bookService.addBook(b);
    }

    @PutMapping("/books/{id}")
    @ResponseBody
    public ResponseEntity<Book> update(@PathVariable Long id, @RequestBody Book b) {
        Book updated = bookService.update(id, b);
        return updated == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(updated);
    }

    @GetMapping("/reservations")
    public String reservations(Model model) {
        model.addAttribute("reservations", bookService.allReservations());
        return "reservations";
    }

    @PostMapping("/reservations/{id}/approve")
    @ResponseBody
    public ResponseEntity<Reservation> approve(@PathVariable Long id, @RequestParam(defaultValue = "true") boolean approve) {
        Reservation r = bookService.approve(id, approve);
        return r == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(r);
    }

    // Admin access
    @DeleteMapping("/books/{id}")
    @ResponseBody
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean removed = bookService.delete(id);
        return removed ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
}
