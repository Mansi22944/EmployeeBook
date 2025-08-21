package com.example.Exchange.service;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import com.example.Exchange.Services.SwapService;
import com.example.Exchange.entity.Book;
import com.example.Exchange.entity.Employee;
import com.example.Exchange.entity.Swaprequest;
import com.example.Exchange.repo.Bookrepo;
import com.example.Exchange.repo.Emplrepo;
import com.example.Exchange.repo.SwapRepo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.*;

public class SwapServiceTest {

    @Mock
    private SwapRepo swapRepo;

    @Mock
    private Emplrepo emplrepo;

    @Mock
    private Bookrepo bookrepo;

    @InjectMocks
    private SwapService swapService;

    private Employee requester;
    private Employee owner;
    private Book book;
    private Swaprequest swaprequest;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        requester = new Employee();
        requester.setId(1L);
        requester.setBooks(new HashSet<>());

        owner = new Employee();
        owner.setId(2L);
        owner.setBooks(new HashSet<>());

        book = new Book();
        book.setId(101L);

        owner.getBooks().add(book);

        swaprequest = new Swaprequest();
        swaprequest.setId(1001L);
        swaprequest.setBook(book);
        swaprequest.setOwner(owner);
        swaprequest.setRequester(requester);
        swaprequest.setRequestDate(LocalDate.now());
        swaprequest.setStatus("PENDING");
    }

    @Test
    void testApproveSwapRequest_Success() {
        when(swapRepo.findById(1001L)).thenReturn(Optional.of(swaprequest));
        when(bookrepo.countAssignedEmployees(book.getId())).thenReturn(3); // Less than max (2) will throw error
        when(emplrepo.save(any(Employee.class))).thenReturn(owner);
        when(swapRepo.save(any(Swaprequest.class))).thenReturn(swaprequest);

        String result = swapService.approveSwapRequest(1001L);
        assertEquals("Swap Approved Successfully", result);
        assertTrue(requester.getBooks().contains(book));
        assertFalse(owner.getBooks().contains(book));
    }

    @Test
    void testApproveSwapRequest_BookAssignedToOnlyTwoEmployees_ShouldFail() {
        when(swapRepo.findById(1001L)).thenReturn(Optional.of(swaprequest));
        when(bookrepo.countAssignedEmployees(book.getId())).thenReturn(2); // Edge case - book is already with 2 employees

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            swapService.approveSwapRequest(1001L);
        });

        assertEquals("Book with ID 101 already assigned to maximum number of Employees (2)", ex.getMessage());
    }

    @Test
    void testCreateSwapRequest_Success() {
        when(emplrepo.findById(2L)).thenReturn(Optional.of(owner));
        when(emplrepo.findById(1L)).thenReturn(Optional.of(requester));
        when(bookrepo.findById(101L)).thenReturn(Optional.of(book));
        when(swapRepo.save(any(Swaprequest.class))).thenReturn(swaprequest);

        Swaprequest created = swapService.createSwapRequest(swaprequest);
        assertNotNull(created);
        assertEquals(1001L, created.getId());
    }

    @Test
    void testDeleteSwapRequest_Success() {
        when(swapRepo.existsById(1001L)).thenReturn(true);
        doNothing().when(swapRepo).deleteById(1001L);
        swapService.deleteSwapRequest(1001L);
        verify(swapRepo, times(1)).deleteById(1001L);
    }

    @Test
    void testDeleteSwapRequest_NotFound() {
        when(swapRepo.existsById(1001L)).thenReturn(false);
        assertThrows(RuntimeException.class, () -> swapService.deleteSwapRequest(1001L));
        
    }
    @Test
    void testUpdateStatus_Success() {
        Swaprequest mockRequest = new Swaprequest();
        mockRequest.setId(1L);
        mockRequest.setStatus("PENDING");

        when(swapRepo.findById(1L)).thenReturn(Optional.of(mockRequest));
        when(swapRepo.save(any())).thenReturn(mockRequest);

        String result = swapService.updateStatus(1L, "APPROVED");

        assertEquals("update", result);
        assertEquals("APPROVED", mockRequest.getStatus());
    }
    @Test
    void testGetSwapRequestsByDateRange() {
        LocalDate start = LocalDate.of(2023, 1, 1);
        LocalDate end = LocalDate.of(2023, 12, 31);

        List<Swaprequest> expectedList = List.of(swaprequest);
        when(swapRepo.findByRequestDateBetween(start, end)).thenReturn(expectedList);

        List<Swaprequest> result = swapService.getSwapRequestsByDateRange(start, end);
        assertEquals(1, result.size());
        assertEquals(swaprequest, result.get(0));
        }
    @Test
    void testGetAllSwapRequests() {
        when(swapRepo.findAll()).thenReturn(List.of(swaprequest));
        List<Swaprequest> all = swapService.getAllSwapRequests();
        assertEquals(1, all.size());
    }
    @Test
    void testGetSwapRequestById() {
        when(swapRepo.findById(1001L)).thenReturn(Optional.of(swaprequest));
        Swaprequest result = swapService.getSwapRequestById(1001L);
        assertNotNull(result);
        assertEquals(swaprequest.getId(), result.getId());
    }
    @Test
    void testSwapBooksWithEmployees_Success() {
        Employee emp1 = new Employee();
        emp1.setId(1L);
        Book b1 = new Book();
        b1.setId(10L);
        emp1.setBooks(new HashSet<>(Set.of(b1)));

        Employee emp2 = new Employee();
        emp2.setId(2L);
        Book b2 = new Book();
        b2.setId(20L);
        emp2.setBooks(new HashSet<>(Set.of(b2)));

        when(emplrepo.findById(1L)).thenReturn(Optional.of(emp1));
        when(emplrepo.findById(2L)).thenReturn(Optional.of(emp2));
        when(bookrepo.findById(10L)).thenReturn(Optional.of(b1));
        when(bookrepo.findById(20L)).thenReturn(Optional.of(b2));
        when(emplrepo.save(any())).thenReturn(emp1);

        String result = swapService.swapbookswithemployees(1L, 10L, 2L, 20L);
        assertEquals("Successfully swap books", result);
        assertTrue(emp1.getBooks().contains(b2));
        assertTrue(emp2.getBooks().contains(b1));
        
        System.out.println(",,,,,");
    }



}
