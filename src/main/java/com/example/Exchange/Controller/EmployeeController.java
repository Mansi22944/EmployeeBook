package com.example.Exchange.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.example.Exchange.Services.Empservice;
import com.example.Exchange.entity.Employee;

import java.util.List;

@RestController
@RequestMapping("/employee")
public class EmployeeController {

    @Autowired
    private Empservice empservice;

    @PostMapping("/with-books")
    public String createEmployeeWithBooks(@RequestBody Employee emp) {
        return empservice.insertEmployeeWithBooks(emp);
    }
    @GetMapping
    public List<Employee> getAllEmployees() {
        return empservice.Getall();
    }

    @GetMapping("/{id}")
    public Employee getEmployeeById(@PathVariable Long id) {
        return empservice.getEmployeeById(id);
    }

    @PutMapping("/{id}")
    public Employee updateEmployee(@PathVariable Long id, @RequestBody Employee updatedEmployee) {
        return empservice.update(id, updatedEmployee);
    }

    @DeleteMapping("/{id}")
    public String deleteEmployee(@PathVariable Long id) {
        return empservice.deleteEmployee(id);
    }
}
