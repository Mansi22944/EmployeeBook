package com.example.Exchange.Controller;

import com.example.Exchange.Services.SwapService;
import com.example.Exchange.entity.Swaprequest;

import io.swagger.v3.oas.annotations.Operation;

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
    @Operation(summary = "${updatestatus.swaprequestById}")
    public String update(@PathVariable long myid,@RequestParam String status)
    {
    	swaprequestService.updateStatus(myid, status);
    	return "update";
    }
    @GetMapping("/date-range")
    @Operation(summary = "Getswap.betweendates")

    public List<Swaprequest> getSwapRequestsByDateRange(@RequestParam LocalDate startDate,
                                                        @RequestParam LocalDate endDate) {
        return swaprequestService.getSwapRequestsByDateRange(startDate, endDate);
    }


    @PostMapping
    @Operation(summary = "${create.swaprequest}")
    public String createSwapRequest(@RequestBody Swaprequest swaprequest) {
        swaprequestService.createSwapRequest(swaprequest);
        return "Swap request created successfully.";
    }

    @GetMapping
    @Operation(summary = "${getswaprequest}")
    public List<Swaprequest> getAllSwapRequests() {
        return swaprequestService.getAllSwapRequests();
    }

    @GetMapping("/{id}")
    @Operation(summary = "${getswaprequest.ById}")
    public Swaprequest getSwapRequestById(@PathVariable Long id) {
        return swaprequestService.getSwapRequestById(id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "${deleteswaprequest.ById}")

    public String deleteSwapRequest(@PathVariable Long id) {
        swaprequestService.deleteSwapRequest(id);
        return "Swap request deleted successfully.";
    }
    @PostMapping("/approve/{id}")
    @Operation(summary = "Approveswaprequest.byID")

    public String approveSwap(@PathVariable Long id) {
        return swaprequestService.approveSwapRequest(id);
    }
@PutMapping("/bokswithemps/{emp1}/{id1}/{emp2}/{id2}")
@Operation(summary = "Swapbooksbetween.twoemployees")

public String swapBooks(
        @PathVariable long emp1,
        @PathVariable long id1,
        @PathVariable long emp2,
        @PathVariable long id2) {
    return swaprequestService.swapbookswithemployees(emp1,id1,emp2, id2);
}

    
}
