package com.example.Exchange.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.Exchange.Services.BookServices;
import com.example.Exchange.entity.Book;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;


@RestController
@RequestMapping("/book")
public class Bookcon {
@Autowired
private BookServices bookServices;

@PostMapping
@Operation(summary = "${uploadBook}")
public String Insert(@Valid @RequestBody Book book)
{
	bookServices.insertAt(book);
	return "Done";
}

@GetMapping
@Operation(summary = "${getAllBook}")
public List<Book> Getall()
{
	return bookServices.Getall()
;}

@GetMapping("/{id}")
@Operation(summary = "${book.getById}")
public Book getBookById(@PathVariable Long id) {
	return bookServices.getBookById(id);
}
@PutMapping("/{id}")
@Operation(summary = "${update.Byid}")
public Book updateBook(@PathVariable Long id,@Valid @RequestBody Book updateBook) {
	
	return bookServices.update(id,updateBook);
	}
@DeleteMapping("/{id}")
@Operation(summary = "${delete.ById}")
public String deleteBook(@PathVariable Long id) {
	bookServices.deleteBook(id);
	return "delete";
}
@PostMapping(value="/csv" , consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
@Operation(summary = "upload.csv")
public String uploadcsvfile(@RequestPart("file") MultipartFile file) {
	bookServices.uploadBooksFromCSV(file);
	return "upload Succesfully csv file";
}
// api for pagination
@GetMapping("/page")
public Page<Book> getPaginatedSortedFilteredPage(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "5") int size,
        @RequestParam(defaultValue = "title") String sortBy,
        @RequestParam(defaultValue = "asc") String direction,
        @RequestParam(defaultValue = "auhtor") String filterField,
        @RequestParam(defaultValue = "") String keyword
) {
    return bookServices.getPaginatedSortedFiltered(page, size, sortBy, direction, filterField, keyword);
}



}
