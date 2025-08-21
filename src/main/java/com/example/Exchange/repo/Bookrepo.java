 package com.example.Exchange.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Exchange.entity.Book;
@Repository
public interface Bookrepo extends JpaRepository<Book, Long>{

	@Query("SELECT SIZE(b.employees) FROM Book b WHERE b.id = :bookId")
	int countAssignedEmployees(@Param("bookId") Long bookId);
	
    Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    
    Page<Book> findByAuthorContainingIgnoreCase(String author, Pageable pageable);



}
