package com.example.Exchange.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.Exchange.Services.BookServices;
import com.example.Exchange.entity.Book;
import com.example.Exchange.repo.Bookrepo;

@RestController
@RequestMapping("/book")
public class Bookcon {
@Autowired
private BookServices bookServices;

@PostMapping
public String Insert(@RequestBody Book book)
{
	bookServices.insert(book);
	return "Done";
}

@GetMapping
public List<Book> Getall()
{
	return bookServices.Getall()
;}

@GetMapping("/{id}")
public Book getBookById(@PathVariable Long id) {
	return bookServices.getBookById(id);
}
@PutMapping("/{id}")
public Book updateBook(@PathVariable Long id,@RequestBody Book updateBook) {
	
	return bookServices.update(id,updateBook);
	}
@DeleteMapping("/{id}")
public String deleteBook(@PathVariable Long id) {
	bookServices.deleteBook(id);
	return "delete";
}



}
