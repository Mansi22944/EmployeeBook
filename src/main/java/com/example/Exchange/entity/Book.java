package com.example.Exchange.entity;
import jakarta.persistence.GeneratedValue;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotNull;
import jakarta.annotation.Generated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "book")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    
    @NotBlank(message = "Title must not be blank")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;
    
	@NotNull
	(message = "Author must not be null")
    @Size(max = 255, message = "Author name must not exceed 255 characters")
    private String author;
    
    
    public Integer getCount() {
		return count;
	}

	
	public void setCount(Integer count) {
		this.count = count;
	}

    @Min(value = 0, message = "Count must be zero or a positive number")
	@Column(nullable = false)
    private Integer count;
   
	@ManyToMany(mappedBy = "books") 
    @JsonIgnore
    private Set<Employee> employees = new HashSet<>();

   

	public Book(Long id, String title, String author, int count) {
	    this.id = id;
	    this.title = title;
	    this.author = author;
	    this.count = count;
	}



	public Book() {
		
	}


	@Override
	public String toString() {
		return "Book [id=" + id + ", title=" + title + ", author=" + author + ", count=" + count + ", employees="
				+ employees + "]";
	}

	public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public Set<Employee> getEmployees() {
        return employees;
    }

    public void setEmployees(Set<Employee> employees) {
        this.employees = employees;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Book book = (Book) o;
        return Objects.equals(id, book.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

}
