package com.example.librarysecurity.service;

import com.example.librarysecurity.model.Book;
import com.example.librarysecurity.model.Reservation;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class BookService {
    private final Map<Long, Book> books = new LinkedHashMap<>();
    private final Map<Long, Reservation> reservations = new LinkedHashMap<>();
    private final AtomicLong idGen = new AtomicLong(100);
    private final AtomicLong resIdGen = new AtomicLong(200);

    public BookService() {
        // seed
        addBook(new Book(null, "Clean Code", "Robert C. Martin", "978-0132350884", true));
        addBook(new Book(null, "Effective Java", "Joshua Bloch", "978-0134685991", true));
        addBook(new Book(null, "Design Patterns", "GoF", "978-0201633610", true));
    }

    public List<Book> publicCatalog() {
        return new ArrayList<>(books.values());
    }

    @PreAuthorize("hasAnyRole('STUDENT','LIBRARIAN','ADMIN')")
    public List<Book> all() {
        return new ArrayList<>(books.values());
    }

    @PostAuthorize("returnObject != null ? returnObject.isAvailable() or hasAnyRole('LIBRARIAN','ADMIN','STUDENT') : true")
    public Book findById(Long id) {
        return books.get(id);
    }

    @PreAuthorize("hasAnyRole('LIBRARIAN','ADMIN')")
    public Book addBook(Book b) {
        long id = idGen.incrementAndGet();
        b.setId(id);
        books.put(id, b);
        return b;
    }

    @PreAuthorize("hasAnyRole('LIBRARIAN','ADMIN')")
    public Book update(Long id, Book update) {
        Book existing = books.get(id);
        if (existing == null) return null;
        existing.setTitle(update.getTitle());
        existing.setAuthor(update.getAuthor());
        existing.setIsbn(update.getIsbn());
        existing.setAvailable(update.isAvailable());
        return existing;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public boolean delete(Long id) {
        return books.remove(id) != null;
    }

    @PreAuthorize("hasAnyRole('STUDENT','LIBRARIAN','ADMIN')")
    public Reservation reserve(Long bookId, String username) {
        long rid = resIdGen.incrementAndGet();
        Reservation r = new Reservation(rid, bookId, username, "PENDING");
        reservations.put(rid, r);
        return r;
    }

    @PreAuthorize("hasAnyRole('LIBRARIAN','ADMIN')")
    public List<Reservation> allReservations() {
        return new ArrayList<>(reservations.values());
    }

    @PreAuthorize("hasAnyRole('LIBRARIAN','ADMIN')")
    public Reservation approve(Long id, boolean approve) {
        Reservation r = reservations.get(id);
        if (r != null) {
            r.setStatus(approve ? "APPROVED" : "REJECTED");
        }
        return r;
    }
}
