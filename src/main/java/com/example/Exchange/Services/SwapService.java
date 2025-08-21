package com.example.Exchange.Services;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.Exchange.entity.Book;
import com.example.Exchange.entity.Employee;
import com.example.Exchange.entity.Swaprequest;
import com.example.Exchange.repo.Bookrepo;
import com.example.Exchange.repo.Emplrepo;
import com.example.Exchange.repo.SwapRepo;

@Service
public class SwapService {

    @Autowired
    private SwapRepo swapRepo;

    @Autowired
    private Emplrepo employeeRepository;

    @Autowired
    private Bookrepo bookRepository;

    public String approveSwapRequest(Long swapRequestId) {
        Swaprequest swapRequest = swapRepo.findById(swapRequestId)
                .orElseThrow(() -> new RuntimeException("Swap Request not found with ID: " + swapRequestId));

        Employee requester = swapRequest.getRequester();
        Employee owner = swapRequest.getOwner();
        Book book = swapRequest.getBook();

        int assignedCount = bookRepository.countAssignedEmployees(book.getId());
        if (assignedCount <= 2) {
            throw new RuntimeException("Book with ID " + book.getId() + " already assigned to maximum number of Employees (2)");
        }

        Set<Book> ownerBooks = owner.getBooks();
        ownerBooks.remove(book);
        owner.setBooks(ownerBooks);

        Set<Book> requesterBooks = requester.getBooks();
        requesterBooks.add(book);
        requester.setBooks(requesterBooks);

        swapRequest.setStatus("APPROVED");

        employeeRepository.save(owner);
        employeeRepository.save(requester);
        swapRepo.save(swapRequest);

        return "Swap Approved Successfully";
    }

    public List<Swaprequest> getSwapRequestsByDateRange(LocalDate startDate, LocalDate endDate) {
        return swapRepo.findByRequestDateBetween(startDate, endDate);
    }

    public String updateStatus(long id, String status) {
        Swaprequest s = swapRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Task with ID " + id + " not found"));
        s.setStatus(status);
        swapRepo.save(s);
        return "update";
    }

    public Swaprequest createSwapRequest(Swaprequest swaprequest) {
        long ownerId = swaprequest.getOwner().getId();
        var owner = employeeRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Owner not found with ID: " + ownerId));

        long requesterId = swaprequest.getRequester().getId();
        var requester = employeeRepository.findById(requesterId)
                .orElseThrow(() -> new RuntimeException("Requester not found with ID: " + requesterId));

        long bookId = swaprequest.getBook().getId();
        var book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with ID: " + bookId));

        swaprequest.setOwner(owner);
        swaprequest.setRequester(requester);
        swaprequest.setBook(book);

        return swapRepo.save(swaprequest);
    }

    public List<Swaprequest> getAllSwapRequests() {
        return swapRepo.findAll();
    }

    public Swaprequest getSwapRequestById(Long id) {
        return swapRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Swaprequest not found with ID: " + id));
    }

    public void deleteSwapRequest(Long id) {
        if (!swapRepo.existsById(id)) {
            throw new RuntimeException("Swaprequest not found with ID: " + id);
        }
        swapRepo.deleteById(id);
    }
    
    public String swapbookswithemployees(long emp1Id, long book1Id,Long em2id,long book2Id) {
        Employee employee1 = employeeRepository.findById(emp1Id)
                .orElseThrow(() -> new RuntimeException("Employee not found with ID: " + emp1Id));

        Book book1 = bookRepository.findById(book1Id)
                .orElseThrow(() -> new RuntimeException("Book not found with ID: " + book1Id));
        Employee employee2 = employeeRepository.findById(em2id)
                .orElseThrow(() -> new RuntimeException("Employee not found with ID: " + em2id));

        Book book2 = bookRepository.findById(book2Id)
                .orElseThrow(() -> new RuntimeException("Book not found with ID: " + book2Id));
        Set<Book> bookSet1 = employee1.getBooks();
        Set<Book> bookSet2 = employee2.getBooks();
        if (!bookSet1.contains(book1)) {
            return "Employee " + emp1Id + " does not have Book " + book1Id;
        }
        if (!bookSet2.contains(book2)) {
            return "Employee " + em2id + " does not have Book " + book2Id;
        }

      
        bookSet1.remove(book1);
        bookSet2.remove(book2);

        bookSet1.add(book2);
        bookSet2.add(book1);

        employeeRepository.save(employee1);
        employeeRepository.save(employee2);
        
        
        
       return "Successfully swap books";
    }
}
