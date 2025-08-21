package com.example.Exchange.Services;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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
    
    
  
    public String insertEmployeeWithBooks(long empId, long bookId) {
        Employee employee = emplrepo.findById(empId)
                .orElseThrow(() -> new RuntimeException("Employee not found with ID: " + empId));

        Book book = bookrepo.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with ID: " + bookId));
        if(book.getCount()<=0)
        {
        	return "Book copy not avaiable";
        }
        if (employee.getBooks().contains(book)) {
            return "Book with ID " + bookId + " is already assigned to Employee with ID " + empId;
        }
        
        employee.getBooks().add(book);

        emplrepo.save(employee);
        book.setCount(book.getCount()-1);
        bookrepo.save(book);
        return "Book with ID " + bookId + " added to Employee with ID " + empId;
    }
      public String insert(Employee employee)
      {
    	  emplrepo.save(employee);
    	  return "insert";
      }

    public List<Employee> getall() {
        return emplrepo.findAll();
    }

    public Employee getEmployeeById(long id) {
        return emplrepo.findById(id).orElseThrow();
    }

    public Employee update(long id, Employee updateEmployee) {
        updateEmployee.setId(id);
        return emplrepo.save(updateEmployee);
    }

    public String deleteEmployee(long id) {
        emplrepo.deleteById(id);
        return "delete";
    }
    public String uploadEmployeeBookMappingCSV(MultipartFile file) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            boolean isHeader = true;
            Map<Long, Employee> employeeMap = new HashMap<>();

            while ((line = reader.readLine()) != null) {
                if (isHeader) { isHeader = false; continue; }
                if (line.trim().isEmpty()) continue;

                String[] data = line.split(",");

                Long empId = Long.parseLong(data[0].trim());
                String empName = data[1].trim();
                String empEmail = data[2].trim();

                Long bookId = Long.parseLong(data[3].trim());
                String bookTitle = data[4].trim();
                String bookAuthor = data[5].trim();

                Employee employee = employeeMap.get(empId);
                if (employee == null) {
                    employee = new Employee();
                    employee.setId(empId);
                    employee.setName(empName);
                    employee.setEmail(empEmail);
                    employee.setBooks(new HashSet<>());
                    employee = emplrepo.save(employee);
                    employeeMap.put(empId, employee);
                }

                Book book = bookrepo.findById(bookId).orElse(null);
                if (book == null) {
                    book = new Book(bookId, bookTitle, bookAuthor, 0);  // Fix: Use correct title/author
                    bookrepo.save(book);
                }

                if (book.getCount() > 0) {
                    employee.getBooks().add(book);
                    book.setCount(book.getCount() - 1);
                    bookrepo.save(book);
                    employeeMap.put(empId, employee);  // Update after modifying
                } else {
                    System.out.println("Book ID " + bookId + " is not available (count 0).");
                }
            }

            // ✅ Only save employees who were actually assigned books
            List<Employee> employeesToSave = employeeMap.values().stream()
                .filter(emp -> emp.getBooks() != null && !emp.getBooks().isEmpty())
                .collect(Collectors.toList());

            if (!employeesToSave.isEmpty()) {
                emplrepo.saveAll(employeesToSave);
            }

        } catch (IOException e) {
            throw new RuntimeException("Failed to upload Mapping CSV", e);
        }

        return "Mapping CSV Uploaded Successfully!";
    }
    
    // method for pagination sorting and filtering
    public Page<Employee> getPaginatedSortedFiltered(int page, int size, String sortBy, String direction, String filterField, String keyword) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        if (filterField.equalsIgnoreCase("name")) {
            return emplrepo.findByNameContainingIgnoreCase(keyword, pageable);
        } else if (filterField.equalsIgnoreCase("email")) {
            return emplrepo.findByEmailContainingIgnoreCase(keyword, pageable);
        } else {
            return emplrepo.findAll(pageable);
        }
    }
    }
    