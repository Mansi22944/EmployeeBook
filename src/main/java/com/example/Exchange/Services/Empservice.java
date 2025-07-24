package com.example.Exchange.Services;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.Exchange.entity.Book;
import com.example.Exchange.entity.Employee;
import com.example.Exchange.repo.Bookrepo;

import com.example.Exchange.repo.Emplrepo;

@Service
public class Empservice {

    @Autowired
    private Emplrepo emplrepo;

    @Autowired
    private Bookrepo bookrepo; 
  
    public String insertEmployeeWithBooks(Employee employee) {
        Set<Book> incomingBooks = employee.getBooks();

        Set<Book> attachedBooks = incomingBooks.stream()
            .map(book -> bookrepo.findById(book.getId())
                .orElseThrow(() -> new RuntimeException("Book not found with ID: " + book.getId())))
            .collect(Collectors.toSet());

        employee.setBooks(attachedBooks);
        emplrepo.save(employee);

        return "Data inserted successfully with Books";
    }

    public List<Employee> Getall() {
        return emplrepo.findAll();
    }

    public Employee getEmployeeById(Long id) {
        return emplrepo.findById(id).orElseThrow();
    }

    public Employee update(Long id, Employee updateEmployee) {
        updateEmployee.setId(id);
        return emplrepo.save(updateEmployee);
    }

    public String deleteEmployee(Long id) {
        emplrepo.deleteById(id);
        return "delete";
    }
}