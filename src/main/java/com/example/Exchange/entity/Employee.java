package com.example.Exchange.entity;

import java.util.HashSet;
import java.util.Set;

import com.example.Exchange.validation.UpperCase;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "e")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
//    @UpperCase
    private String name;
    
    private String email;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "employee_books",
            joinColumns = @JoinColumn(name = "employee_id"),
            inverseJoinColumns = @JoinColumn(name = "book_id") 
        )
    private Set<Book> books = new HashSet<>();

    public Employee() {
        
    }
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Set<Book> getBooks() {
        return books;
    }


    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setBooks(Set<Book> books) {
        this.books = (books != null) ? books : new HashSet<>();
    }
}
