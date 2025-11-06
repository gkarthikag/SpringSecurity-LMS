package com.example.librarysecurity.model;

public class Reservation {
    private Long id;
    private Long bookId;
    private String username;
    private String status; // PENDING, APPROVED, REJECTED

    public Reservation() {}

    public Reservation(Long id, Long bookId, String username, String status) {
        this.id = id;
        this.bookId = bookId;
        this.username = username;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
