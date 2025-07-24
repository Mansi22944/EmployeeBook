package com.example.Exchange.Services;

import com.example.Exchange.entity.Swaprequest;
import com.example.Exchange.repo.Bookrepo;
import com.example.Exchange.repo.Emplrepo;
import com.example.Exchange.repo.SwapRepo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class SwapService {

    @Autowired
    private SwapRepo swapRepo;
    
    @Autowired
    private Emplrepo employeeRepository;

    @Autowired
    private Bookrepo bookRepository;
    public List<Swaprequest> getSwapRequestsByDateRange(LocalDate startDate, LocalDate endDate) {
        return swapRepo.findByRequestDateBetween(startDate, endDate);
    }
    public String updateStatus(long id,String status)
	{
		Swaprequest s= swapRepo.findById(id).orElseThrow(() -> new RuntimeException("Task with ID " + id + " not found"));
		s.setStatus(status);
		swapRepo.save(s);
		return "update";
	}

    public Swaprequest createSwapRequest(Swaprequest swaprequest) {
        Long ownerId = swaprequest.getOwner().getId();
        var owner = employeeRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Owner not found with ID: " + ownerId));

        Long requesterId = swaprequest.getRequester().getId();
        var requester = employeeRepository.findById(requesterId)
                .orElseThrow(() -> new RuntimeException("Requester not found with ID: " + requesterId));

        Long bookId = swaprequest.getBook().getId();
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
}
