package com.example.Exchange.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.Exchange.Services.Empservice;
import com.example.Exchange.entity.Employee;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/employee")
public class EmployeeController {

    @Autowired
    private Empservice empservice;

    @PostMapping("/with-books/{empId}/{bookId}")
    @Operation(summary = "${employee.save}")
    public String createEmployeeWithBooks(@PathVariable("empId")long empId,@PathVariable("bookId")long bookId) {
        return empservice.insertEmployeeWithBooks(empId,bookId);
    }
    
    
    @GetMapping
    @Operation(summary = "${employee.save}")
    public List<Employee> getAllEmployees() {
        return empservice.getall();
    }
    @PostMapping("/insert")
    @Operation(summary = "${employee.postdata}")
    public String Insert(@Valid @RequestBody Employee employee) {
    	 empservice.insert(employee);  
    	 return "Done";
    	 }

    @GetMapping("/{id}")
    @Operation(summary = "${employee.getById}")
    public Employee getEmployeeById(@PathVariable Long id) {
        return empservice.getEmployeeById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "${employee.updateById}")
    public Employee updateEmployee(@PathVariable Long id, @RequestBody Employee updatedEmployee) {
        return empservice.update(id, updatedEmployee);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "${deleted.}")
    public String deleteEmployee(@PathVariable Long id) {
        return empservice.deleteEmployee(id);
    }
    @PostMapping(value = "/upload/mapping", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "${csv.upload}")
    public String uploadMappingCSV(@RequestParam("file") MultipartFile file) throws IOException {
   empservice.uploadEmployeeBookMappingCSV(file);
   return "upload mapping csv file succesfully";
    }
    
    @GetMapping("/pages")
    public Page<Employee> getPaginatedSortedFilteredEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "name") String filterField,
            @RequestParam(defaultValue = "") String keyword
    ) {
        return empservice.getPaginatedSortedFiltered(page, size, sortBy, direction, filterField, keyword);
    }

    
}
