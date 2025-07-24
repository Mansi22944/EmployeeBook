package com.example.Exchange.Services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.Exchange.entity.Book;
import com.example.Exchange.repo.Bookrepo;

@Service
public class BookServices {
	@Autowired
	private Bookrepo bookrepo;
	
	public String insert( Book book)
	{
		bookrepo.save(book);
		return "Done";
	}
	public List<Book> Getall()
	{
		return bookrepo.findAll()
	;}
	public Book getBookById( Long id) {
		return bookrepo.findById(id).orElseThrow();
	}
	
	public Book update( Long id, Book updateBook) {
		updateBook.setId(id);
		return bookrepo.save(updateBook);
		}
	
	public String deleteBook( Long id) {
		bookrepo.deleteById(id);
		return "delete";
	}
}
