package com.example.Exchange.entity;

import jakarta.persistence.Table;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
@Table(name="swap")
public class Swaprequest {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
	
	@ManyToOne
	@JoinColumn(name="requester_id")
	private Employee requester;
	
	@ManyToOne
	@JoinColumn(name="owner_id")
	private Employee owner;
	
	@ManyToOne
	@JoinColumn(name="book_id")
	private Book book;
	
	private  String status;
		
	private LocalDate requestDate;

	public Long getId() {
		return id;
	}

	public Employee getRequester() {
		return requester;
	}

	public Employee getOwner() {
		return owner;
	}

	public Book getBook() {
		return book;
	}

	public String getStatus() {
		return status;
	}

	public LocalDate getRequestDate() {
		return requestDate;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setRequester(Employee requester) {
		this.requester = requester;
	}

	public void setOwner(Employee owner) {
		this.owner = owner;
	}

	public void setBook(Book book) {
		this.book = book;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public void setRequestDate(LocalDate requestDate) {
		this.requestDate = requestDate;
	}

	public Swaprequest() {
		
	}

	@Override
	public String toString() {
		return "Swaprequest [id=" + id + ", requester=" + requester + ", owner=" + owner + ", book=" + book
				+ ", status=" + status + ", requestDate=" + requestDate + "]";
	}
	
	
	
	
	
}
