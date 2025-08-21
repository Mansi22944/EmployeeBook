package com.example.Exchange.Controller;


import com.example.Exchange.Services.SwapService;
import com.example.Exchange.entity.Swaprequest;
import com.example.Exchange.entity.Employee;
import com.example.Exchange.entity.Book;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(SwaprequestController.class)
public class SwapConTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SwapService swapService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testCreateSwapRequest() throws Exception {
        Swaprequest swap = new Swaprequest();
        swap.setId(1L);
        swap.setStatus("Pending");
        swap.setRequestDate(LocalDate.now());


        mockMvc.perform(post("/swap")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(swap)))
                .andExpect(status().isOk())
                .andExpect(content().string("Swap request created successfully."));
    }

    @Test
    public void testGetAllSwapRequests() throws Exception {
        Swaprequest s1 = new Swaprequest();
        s1.setId(1L);
        s1.setStatus("Pending");

        Swaprequest s2 = new Swaprequest();
        s2.setId(2L);
        s2.setStatus("Approved");

        when(swapService.getAllSwapRequests()).thenReturn(Arrays.asList(s1, s2));

        mockMvc.perform(get("/swap"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    public void testGetSwapRequestById() throws Exception {
        Swaprequest swap = new Swaprequest();
        swap.setId(1L);
        swap.setStatus("Pending");

        when(swapService.getSwapRequestById(1L)).thenReturn(swap);

        mockMvc.perform(get("/swap/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    public void testDeleteSwapRequest() throws Exception {
        doNothing().when(swapService).deleteSwapRequest(1L);

        mockMvc.perform(delete("/swap/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Swap request deleted successfully."));
    }

    @Test
    public void testApproveSwap() throws Exception {
        when(swapService.approveSwapRequest(1L)).thenReturn("Approved");

        mockMvc.perform(post("/swap/approve/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Approved"));
    }

    @Test
    public void testUpdateStatus() throws Exception {

        mockMvc.perform(put("/swap/1/status")
                .param("status", "Approved"))
                .andExpect(status().isOk())
                .andExpect(content().string("update"));
    }

    @Test
    public void testGetSwapRequestsByDateRange() throws Exception {
        Swaprequest s1 = new Swaprequest();
        s1.setId(1L);
        s1.setRequestDate(LocalDate.of(2023, 8, 1));

        Swaprequest s2 = new Swaprequest();
        s2.setId(2L);
        s2.setRequestDate(LocalDate.of(2023, 8, 5));

        List<Swaprequest> result = Arrays.asList(s1, s2);

        when(swapService.getSwapRequestsByDateRange(LocalDate.of(2023, 8, 1), LocalDate.of(2023, 8, 10)))
                .thenReturn(result);

        mockMvc.perform(get("/swap/date-range")
                .param("startDate", "2023-08-01")
                .param("endDate", "2023-08-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    public void testSwapBooksWithEmployees() throws Exception {
        when(swapService.swapbookswithemployees(1L, 101L, 2L, 102L))
                .thenReturn("Swap Successful");

        mockMvc.perform(put("/swap/bokswithemps/1/101/2/102"))
                .andExpect(status().isOk())
                .andExpect(content().string("Swap Successful"));
    }
}
