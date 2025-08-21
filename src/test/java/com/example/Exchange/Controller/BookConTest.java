package com.example.Exchange.Controller;


import com.example.Exchange.Services.BookServices;
import com.example.Exchange.entity.Book;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(Bookcon.class)
public class BookConTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookServices bookServices;

    private Book sampleBook;

    @BeforeEach
    void setUp() {
        sampleBook = new Book(1L, "Java Book", "Author X", 10);
    }

    @Test
    void testInsertBook() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        String bookJson = mapper.writeValueAsString(sampleBook);

        mockMvc.perform(post("/book")
                .contentType(MediaType.APPLICATION_JSON)
                .content(bookJson))
                .andExpect(status().isOk())
                .andExpect(content().string("Done"));

        verify(bookServices, times(1)).insertAt(any(Book.class));
    }

    @Test
    void testGetAllBooks() throws Exception {
        when(bookServices.Getall()).thenReturn(List.of(sampleBook));

        mockMvc.perform(get("/book"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Java Book"));
    }

    @Test
    void testGetBookById() throws Exception {
        when(bookServices.getBookById(1L)).thenReturn(sampleBook);

        mockMvc.perform(get("/book/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("Author X"));
    }

    @Test
    void testUpdateBook() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        String bookJson = mapper.writeValueAsString(sampleBook);

        when(bookServices.update(eq(1L), any(Book.class))).thenReturn(sampleBook);

        mockMvc.perform(put("/book/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(bookJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java Book"));
    }

    @Test
    void testDeleteBook() throws Exception {

        mockMvc.perform(delete("/book/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("delete"));

        verify(bookServices, times(1)).deleteBook(1L);
    }
    @Test
    void testUploadCsvFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "file",                        
            "books.csv",                   
            "text/csv",                    
            "id,title,author,count\n1,Java Book,Author X,10".getBytes() // file content bytes
        );


        mockMvc.perform(multipart("/book/csv")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(content().string("upload Succesfully csv file"));

        verify(bookServices, times(1)).uploadBooksFromCSV(any());
        
        System.out.println("-------");
    }
}
