package com.example.Exchange.repo;

import com.example.Exchange.entity.Employee;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface Emplrepo extends JpaRepository<Employee, Long> {

    Object saveAll = null;

	@Query("SELECT DISTINCT e FROM Employee e LEFT JOIN FETCH e.books WHERE e.id = :id")
    Employee findByIdWithBooks(@Param("id") Long id);

    @Query("SELECT DISTINCT e FROM Employee e LEFT JOIN FETCH e.books")
    List<Employee> findAllWithBooks();

    Page<Employee> findByNameContainingIgnoreCase(String name, Pageable pageable);
    Page<Employee> findByEmailContainingIgnoreCase(String email, Pageable pageable);
    
}
