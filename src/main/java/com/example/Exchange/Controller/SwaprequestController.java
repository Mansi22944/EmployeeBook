package com.example.Exchange.Controller;

import com.example.Exchange.Services.SwapService;
import com.example.Exchange.entity.Swaprequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/swap")
public class SwaprequestController {

    @Autowired
    private SwapService swaprequestService;
    
    @PutMapping("/{myid}/status")
    public String update(@PathVariable long myid,@RequestParam String status)
    {
    	swaprequestService.updateStatus(myid, status);
    	return "update";
    }
    @GetMapping("/date-range")
    public List<Swaprequest> getSwapRequestsByDateRange(@RequestParam LocalDate startDate,
                                                        @RequestParam LocalDate endDate) {
        return swaprequestService.getSwapRequestsByDateRange(startDate, endDate);
    }


    @PostMapping
    public String createSwapRequest(@RequestBody Swaprequest swaprequest) {
        swaprequestService.createSwapRequest(swaprequest);
        return "Swap request created successfully.";
    }

    @GetMapping
    public List<Swaprequest> getAllSwapRequests() {
        return swaprequestService.getAllSwapRequests();
    }

    @GetMapping("/{id}")
    public Swaprequest getSwapRequestById(@PathVariable Long id) {
        return swaprequestService.getSwapRequestById(id);
    }

    @DeleteMapping("/{id}")
    public String deleteSwapRequest(@PathVariable Long id) {
        swaprequestService.deleteSwapRequest(id);
        return "Swap request deleted successfully.";
    }
}
