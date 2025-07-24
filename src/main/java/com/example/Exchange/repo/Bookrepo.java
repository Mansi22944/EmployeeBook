package com.example.Exchange.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.Exchange.entity.Book;
@Repository
public interface Bookrepo extends JpaRepository<Book, Long>{

}
