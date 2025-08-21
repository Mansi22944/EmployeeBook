
package com.example.Exchange.Services;

import org.springframework.data.domain.Pageable;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.web.multipart.MultipartFile;

import com.example.Exchange.entity.Book;
import com.example.Exchange.exception.BookNotFoundException;
import com.example.Exchange.exception.FileEmptyException;
import com.example.Exchange.repo.Bookrepo;

@Service
public class BookServices {
	@Autowired
	private Bookrepo bookrepo;
	
	
	
	
	public String insertAt( Book book)
	{
		bookrepo.save(book);
		return "Done";
	}
	public List<Book> Getall()
	{
		return bookrepo.findAll()
	;}
	public Book getBookById( long id) {
		return bookrepo.findById(id).orElseThrow(()->new BookNotFoundException("Book with id" + id + "not found"));
	}
	
	public Book update( long id, Book updateBook) {
		updateBook.setId(id);
		return bookrepo.save(updateBook);
		}
	
	public String deleteBook( long id) {
		bookrepo.deleteById(id);
		return "delete";
	}
	// method for pagination
	public Page<Book> getPaginatedPage(int page, int size) {
	    Pageable pageable = PageRequest.of(page, size);
	    return bookrepo.findAll(pageable);
	}

	
	public String uploadBooksFromCSV(MultipartFile file) {
	    if (file.isEmpty()) {
	        throw new FileEmptyException("CSV file is empty!");
	    }

	    try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
	        String line;
	        boolean isHeader = true;
	        List<Book> books = new ArrayList<>();

	        while ((line = reader.readLine()) != null) {
	            if (isHeader) {
	                isHeader = false;
	                continue;
	            }
	            if (line.isEmpty()) {
	                continue; 
	            }
	            String[] data = line.split(",");
	            if (data.length<4) {
	                continue;
	            }

	            String idStr = data[0].trim();
	            String title = data[1].trim();
	            String author = data[2].trim();
	            String countStr = data[3].trim();

	            if (title.isEmpty() || author.isEmpty() || countStr.isEmpty()) {
	                continue;
	            }

	            Book book = new Book();
	            if (!idStr.isEmpty()) {
	                try {
	                    book.setId(Long.parseLong(idStr));
	                } catch (NumberFormatException e) {
	                  
	                    continue;
	                }
	            }

	            book.setTitle(title);
	            book.setAuthor(author);

	            try {
	                book.setCount(Integer.parseInt(countStr));
	            } catch (NumberFormatException e) {
	                continue;
	            }

	            books.add(book);
	        }

	        bookrepo.saveAll(books);
	        return "CSV upload successful. " + books.size() + " records saved.";

	    } catch (IOException e) {
	        e.printStackTrace();
	        return "Error processing CSV file.";
	    }
	}
	public Page<Book> getPaginatedSortedFiltered(int page, int size, String sortBy, String direction, String filterField, String keyword) {
	    Sort sort = direction.equalsIgnoreCase("desc")
	            ? Sort.by(sortBy).descending()
	            : Sort.by(sortBy).ascending();
	
	    Pageable pageable = PageRequest.of(page, size, sort);
	
	    if (keyword == null || keyword.isBlank()) {
	        return bookrepo.findAll(pageable); // No filtering
	    }
	
	    // ✅ Conditional filtering by field
	    switch (filterField.toLowerCase()) {
	        case "title":
	            return bookrepo.findByTitleContainingIgnoreCase(keyword, pageable);
	        case "author":
	            return bookrepo.findByAuthorContainingIgnoreCase(keyword, pageable);
	        default:
	            return bookrepo.findAll(pageable); // fallback
	    }
	}
	
	
}
