package com.example.Exchange.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import com.example.Exchange.Services.Empservice;
import com.example.Exchange.entity.Book;
import com.example.Exchange.entity.Employee;
import com.example.Exchange.repo.Bookrepo;
import com.example.Exchange.repo.Emplrepo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

@ExtendWith(MockitoExtension.class)
public class EmpserviceTest {

    @Mock
    private Bookrepo bookrepo;

    @Mock
    private Emplrepo emplrepo;

    @InjectMocks
    private Empservice empservice;
    
    @Test
    public void testInsertEmployee() {
        Employee employee = new Employee();
        when(emplrepo.save(employee)).thenReturn(employee);

        String result = empservice.insert(employee);
        assertEquals("insert", result);
        verify(emplrepo, times(1)).save(employee);
    }

    @Test
    public void testGetAllEmployees() {
        Employee emp1 = new Employee();
        Employee emp2 = new Employee();
        List<Employee> employees = Arrays.asList(emp1, emp2);
        when(emplrepo.findAll()).thenReturn(employees);

        List<Employee> result = empservice.getall(); 
        assertEquals(2, result.size());
    }

    @Test
    public void testGetEmployeeById_Found() {
        Employee emp = new Employee();
        emp.setId(1L);
        when(emplrepo.findById(1L)).thenReturn(Optional.of(emp));

        Employee result = empservice.getEmployeeById(1L);  
        assertEquals(1L, result.getId());
    }

    @Test
    public void testUpdateEmployee() {
        Employee updateEmp = new Employee();
        updateEmp.setName("UpdatedName");

        Employee savedEmp = new Employee();
        savedEmp.setId(1L);
        savedEmp.setName("UpdatedName");

        when(emplrepo.save(any(Employee.class))).thenReturn(savedEmp);

        Employee result = empservice.update(1L, updateEmp);
        assertEquals(1L, result.getId());
        assertEquals("UpdatedName", result.getName());
    }

    @Test
    public void testDeleteEmployee() {
        doNothing().when(emplrepo).deleteById(1L);

        String result = empservice.deleteEmployee(1L); 
        assertEquals("delete", result);

        verify(emplrepo, times(1)).deleteById(1L);
    }
    

    @Test
    public void testInsertEmployeeWithBooks_Success() {
        Employee emp = new Employee();
        emp.setId(1L);
        emp.setBooks(new HashSet<>());

        Book book = new Book();
        book.setId(10L);
        book.setCount(5);

        when(emplrepo.findById(1L)).thenReturn(Optional.of(emp));
        when(bookrepo.findById(10L)).thenReturn(Optional.of(book));
        when(emplrepo.save(emp)).thenReturn(emp);
        when(bookrepo.save(book)).thenReturn(book);

        String result = empservice.insertEmployeeWithBooks(1L, 10L);
        assertEquals("Book with ID 10 added to Employee with ID 1", result);
        assertTrue(emp.getBooks().contains(book));
        assertEquals(4, book.getCount());

        verify(emplrepo, times(1)).save(emp);
        verify(bookrepo, times(1)).save(book);
    }

    @Test
    public void testInsertEmployeeWithBooks_BookNotAvailable() {
        Employee emp = new Employee();
        emp.setId(1L);
        emp.setBooks(new HashSet<>());

        Book book = new Book();
        book.setId(10L);
        book.setCount(0);

        when(emplrepo.findById(1L)).thenReturn(Optional.of(emp));
        when(bookrepo.findById(10L)).thenReturn(Optional.of(book));

        String result = empservice.insertEmployeeWithBooks(1L, 10L);
        assertEquals("Book copy not avaiable", result);

        verify(emplrepo, never()).save(any());
        verify(bookrepo, never()).save(any());
    }

    @Test
    public void testInsertEmployeeWithBooks_AlreadyAssigned() {
        Employee emp = new Employee();
        emp.setId(1L);
        Book book = new Book();
        book.setId(10L);
        book.setCount(5);
        emp.setBooks(new HashSet<>(Arrays.asList(book)));

        when(emplrepo.findById(1L)).thenReturn(Optional.of(emp));
        when(bookrepo.findById(10L)).thenReturn(Optional.of(book));

        String result = empservice.insertEmployeeWithBooks(1L, 10L);
        assertEquals("Book with ID 10 is already assigned to Employee with ID 1", result);

        verify(emplrepo, never()).save(any());
        verify(bookrepo, never()).save(any());
       
    }
    
        
        @Test
        public void testUploadEmployeeBookMappingCSV_Success() throws Exception {
            String csvContent = "empId,empName,empEmail,bookId,bookTitle,bookAuthor\n" +
                                "1,John Doe,john@example.com,10,Java Basics,Author A\n" +
                                "2,Jane Smith,jane@example.com,20,Spring Boot,Author B\n";

            MultipartFile file = new MockMultipartFile(
                    "file", 
                    "employees.csv", 
                    "text/csv", 
                    csvContent.getBytes(StandardCharsets.UTF_8)
            );

            Employee emp1 = new Employee();
            emp1.setId(1L);
            emp1.setBooks(new HashSet<>());

            Employee emp2 = new Employee();
            emp2.setId(2L);
            emp2.setBooks(new HashSet<>());

            Book book1 = new Book();
            book1.setId(10L);
            book1.setCount(5);

            Book book2 = new Book();
            book2.setId(20L);
            book2.setCount(3);

            when(emplrepo.save(any(Employee.class))).thenAnswer(i -> i.getArgument(0));
            when(emplrepo.saveAll(anyCollection())).thenReturn(Arrays.asList(emp1, emp2));

            when(bookrepo.findById(10L)).thenReturn(Optional.of(book1));
            when(bookrepo.findById(20L)).thenReturn(Optional.of(book2));
            when(bookrepo.save(any(Book.class))).thenAnswer(i -> i.getArgument(0));

            String result = empservice.uploadEmployeeBookMappingCSV(file);

            assertNotNull(result);
            System.out.println("Result: " + result);

            assert(result.toLowerCase().contains("success"));

            verify(emplrepo, atLeastOnce()).save(any(Employee.class));
            verify(bookrepo, atLeastOnce()).save(any(Book.class));
        }

        @Test
        public void testUploadEmployeeBookMappingCSV_BookCountZero() throws Exception {
            String csvContent = "empId,empName,empEmail,bookId,bookTitle,bookAuthor\n" +
                                "1,John Doe,john@example.com,10,Java Basics,Author A\n";

            MultipartFile file = new MockMultipartFile(
                    "file", 
                    "employees.csv", 
                    "text/csv", 
                    csvContent.getBytes(StandardCharsets.UTF_8)
            );

            Employee emp1 = new Employee();
            emp1.setId(1L);
            emp1.setBooks(new HashSet<>());

            Book book1 = new Book();
            book1.setId(10L);
            book1.setCount(0); 

            when(bookrepo.findById(10L)).thenReturn(Optional.of(book1));
            when(emplrepo.save(any(Employee.class))).thenReturn(emp1); 

            String result = empservice.uploadEmployeeBookMappingCSV(file);

            assertNotNull(result);
            assertTrue(result.toLowerCase().contains("success") 
                    || result.toLowerCase().contains("not available")
                    || result.toLowerCase().contains("copy not available"));

            verify(emplrepo).save(any(Employee.class));
        }

        @Test
        public void testUploadEmployeeBookMappingCSV_IOException() throws Exception {
            MultipartFile file = mock(MultipartFile.class);

            when(file.getInputStream()).thenThrow(new java.io.IOException("Simulated IO Exception"));

            RuntimeException exception = assertThrows(RuntimeException.class, () -> {
                empservice.uploadEmployeeBookMappingCSV(file);
            });

            assertTrue(exception.getMessage().contains("Failed to upload Mapping CSV"));
            
            
        }
        @Test
        public void testUploadEmployeeBookMappingCSV_BookNotExist() throws Exception {
            String csvContent = "empId,empName,empEmail,bookId,bookTitle,bookAuthor\n" +
                                "1,Ravi,ravi@example.com,99,New Book,New Author\n";

            MultipartFile file = new MockMultipartFile(
                    "file",
                    "employees.csv",
                    "text/csv",
                    csvContent.getBytes(StandardCharsets.UTF_8)
            );

            Employee emp = new Employee();
            emp.setId(1L);
            emp.setName("Ravi");
            emp.setEmail("ravi@example.com");
            emp.setBooks(new HashSet<>());

            when(emplrepo.save(any(Employee.class))).thenReturn(emp);

            when(bookrepo.findById(99L)).thenReturn(Optional.empty());

            
            String result = empservice.uploadEmployeeBookMappingCSV(file);

            assertNotNull(result);
            assertTrue(result.toLowerCase().contains("success"));

            verify(bookrepo).save(any(Book.class)); 
            verify(emplrepo).save(any(Employee.class));
            
            
            System.out.println("11111111111");
        }

            
        }

            


        

    


