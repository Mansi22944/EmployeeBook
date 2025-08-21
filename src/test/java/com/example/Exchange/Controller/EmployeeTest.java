package com.example.Exchange.Controller;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.Exchange.Services.Empservice;
import com.example.Exchange.entity.Employee;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

@WebMvcTest(EmployeeController.class)
public class EmployeeTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private Empservice empservice;

    @Autowired
    private ObjectMapper objectMapper;  

    @Test
    public void testGetAllEmployees() throws Exception {
        Employee emp1 = new Employee();
        emp1.setId(1L);
        emp1.setName("John");

        Employee emp2 = new Employee();
        emp2.setId(2L);
        emp2.setName("Jane");

        List<Employee> employees = Arrays.asList(emp1, emp2);

        when(empservice.getall()).thenReturn(employees);

        mockMvc.perform(get("/employee"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.length()").value(2))
               .andExpect(jsonPath("$[0].name").value("John"))
               .andExpect(jsonPath("$[1].name").value("Jane"));
    }

    @Test
    public void testInsertEmployee() throws Exception {
        Employee emp = new Employee();
        emp.setId(1L);
        emp.setName("John");
        emp.setEmail("john@example.com");  

        when(empservice.insert(any(Employee.class))).thenReturn("insert");

        mockMvc.perform(post("/employee/insert")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emp)));
    }

    @Test
    public void testGetEmployeeById() throws Exception {
        Employee emp = new Employee();
        emp.setId(1L);
        emp.setName("John");

        when(empservice.getEmployeeById(1L)).thenReturn(emp);

        mockMvc.perform(get("/employee/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.id").value(1L))
               .andExpect(jsonPath("$.name").value("John"));
    }

    @Test
    public void testUpdateEmployee() throws Exception {
        Employee emp = new Employee();
        emp.setId(1L);
        emp.setName("UpdatedName");

        when(empservice.update(anyLong(), any(Employee.class))).thenReturn(emp);

        mockMvc.perform(put("/employee/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emp)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.id").value(1L))
               .andExpect(jsonPath("$.name").value("UpdatedName"));
    }

    @Test
    public void testDeleteEmployee() throws Exception {
        when(empservice.deleteEmployee(1L)).thenReturn("delete");

        mockMvc.perform(delete("/employee/1"))
               .andExpect(status().isOk())
               .andExpect(content().string("delete"));
    }

    @Test
    public void testCreateEmployeeWithBooks() throws Exception {
        when(empservice.insertEmployeeWithBooks(1L, 10L))
            .thenReturn("Book with ID 10 added to Employee with ID 1");

        mockMvc.perform(post("/employee/with-books/1/10"))
               .andExpect(status().isOk())
               .andExpect(content().string("Book with ID 10 added to Employee with ID 1"));
    }

    @Test
    public void testUploadMappingCSV() throws Exception {
        String csvContent = "empId,empName,empEmail,bookId,bookTitle,bookAuthor\n" +
                            "1,John Doe,john@example.com,10,Java Basics,Author A\n";

        MockMultipartFile file = new MockMultipartFile(
            "file", "employees.csv", "text/csv", csvContent.getBytes()
        );

        when(empservice.uploadEmployeeBookMappingCSV(file)).thenReturn("Mapping CSV Uploaded Successfully!");

        mockMvc.perform(multipart("/employee/upload/mapping")
                .file(file))
               .andExpect(status().isOk());
        System.out.println("==========");
    }
}
