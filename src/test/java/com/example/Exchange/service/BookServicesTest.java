package com.example.Exchange.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import com.example.Exchange.Services.BookServices;
import com.example.Exchange.entity.Book;
import com.example.Exchange.exception.BookNotFoundException;
import com.example.Exchange.exception.FileEmptyException;
import com.example.Exchange.repo.Bookrepo;

@ExtendWith(MockitoExtension.class)
class BookServicesTest {

    @InjectMocks
    private BookServices bookService;

    @Mock
    private Bookrepo bookrepo;

    private Book book;

    @BeforeEach
    void setUp() {
        book = new Book(1L, "Test Title", "Test Author", 5);
    }

    @Test
    void testInsertAt() {
        when(bookrepo.save(book)).thenReturn(book);

        String result = bookService.insertAt(book);
        assertEquals("Done", result);
        verify(bookrepo, times(1)).save(book);
    }

    @Test
    void testGetall() {
        List<Book> books = Arrays.asList(book);
        when(bookrepo.findAll()).thenReturn(books);

        List<Book> result = bookService.Getall();
        assertEquals(1, result.size());
        verify(bookrepo, times(1)).findAll();
    }

    @Test
    void testGetBookById_Found() {
        when(bookrepo.findById(1L)).thenReturn(Optional.of(book));

        Book result = bookService.getBookById(1L);
        assertNotNull(result, "The returned book should not be null");
        assertEquals(1L, result.getId(), "The book ID should be 1");
    }

    @Test
    void testGetBookById_NotFound() {
        when(bookrepo.findById(1L)).thenReturn(Optional.empty());

        assertThrows(BookNotFoundException.class, () -> bookService.getBookById(1L));
    }

    @Test
    void testUpdate() {
        Book updatedBook = new Book(1L, "Updated Title", "Updated Author", 10);
        when(bookrepo.save(any(Book.class))).thenReturn(updatedBook);

        Book result = bookService.update(1L, updatedBook);
        assertEquals("Updated Title", result.getTitle());
        verify(bookrepo, times(1)).save(any(Book.class));
    }

    @Test
    void testDeleteBook() {
        doNothing().when(bookrepo).deleteById(1L);

        String result = bookService.deleteBook(1L);
        assertEquals("delete", result);
        verify(bookrepo, times(1)).deleteById(1L);
    }

    @Test
    void testUploadBooksFromCSV_Success() throws Exception {
        String csvContent = "id,title,author,count\n1,Book One,Author One,3\n2,Book Two,Author Two,5\n";
        InputStream is = new ByteArrayInputStream(csvContent.getBytes());
        MultipartFile file = new MockMultipartFile("file", "books.csv", "text/csv", is);

        when(bookrepo.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        String result = bookService.uploadBooksFromCSV(file);

        assertTrue(result.contains("CSV upload successful"));
        verify(bookrepo, times(1)).saveAll(anyList());
    }

    @Test
    void testUploadBooksFromCSV_EmptyFile() {
        MultipartFile file = new MockMultipartFile("file", "empty.csv", "text/csv", new byte[0]);

        assertThrows(FileEmptyException.class, () -> bookService.uploadBooksFromCSV(file));
    }

    @Test
    void testUploadBooksFromCSV_SkipShortRow() throws Exception {
        String csvContent = "id,title,author,count\n1,Book One,Author One\n2,Book Two,Author Two,5\n";
        InputStream is = new ByteArrayInputStream(csvContent.getBytes());
        MultipartFile file = new MockMultipartFile("file", "books.csv", "text/csv", is);

        when(bookrepo.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        String result = bookService.uploadBooksFromCSV(file);

        assertTrue(result.contains("CSV upload successful"));
        verify(bookrepo, times(1)).saveAll(anyList());
    }

    @Test
    void testUploadBooksFromCSV_SkipEmptyFields() throws Exception {
        String csvContent = "id,title,author,count\n1,,Author One,3\n2,Book Two,,5\n3,Book Three,Author Three,\n4,Book Four,Author Four,10\n";
        InputStream is = new ByteArrayInputStream(csvContent.getBytes());
        MultipartFile file = new MockMultipartFile("file", "books.csv", "text/csv", is);

        when(bookrepo.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        String result = bookService.uploadBooksFromCSV(file);

        assertTrue(result.contains("CSV upload successful"));
        verify(bookrepo, times(1)).saveAll(anyList());
    }

    @Test
    void testUploadBooksFromCSV_SkipInvalidId() throws Exception {
        String csvContent = "id,title,author,count\nabc,Book One,Author One,3\n2,Book Two,Author Two,5\n";
        InputStream is = new ByteArrayInputStream(csvContent.getBytes());
        MultipartFile file = new MockMultipartFile("file", "books.csv", "text/csv", is);

        when(bookrepo.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        String result = bookService.uploadBooksFromCSV(file);

        assertTrue(result.contains("CSV upload successful"));
        verify(bookrepo, times(1)).saveAll(anyList());
    }

    @Test
    void testUploadBooksFromCSV_SkipInvalidCount() throws Exception {
        String csvContent = "id,title,author,count\n1,Book One,Author One,xyz\n2,Book Two,Author Two,5\n";
        InputStream is = new ByteArrayInputStream(csvContent.getBytes());
        MultipartFile file = new MockMultipartFile("file", "books.csv", "text/csv", is);

        when(bookrepo.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        String result = bookService.uploadBooksFromCSV(file);

        assertTrue(result.contains("CSV upload successful"));
        verify(bookrepo, times(1)).saveAll(anyList());
    }

    @Test
    void testUploadBooksFromCSV_IOException() throws Exception {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getInputStream()).thenThrow(new IOException("IO error"));

        String result = bookService.uploadBooksFromCSV(file);

        assertEquals("Error processing CSV file.", result);
    }
    @Test
    void testUploadBooksFromCSV_OnlyHeader() throws Exception {
        String csvContent = "id,title,author,count\n";
        InputStream is = new ByteArrayInputStream(csvContent.getBytes());
        MultipartFile file = new MockMultipartFile("file", "books.csv", "text/csv", is);

        when(bookrepo.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        String result = bookService.uploadBooksFromCSV(file);

        assertTrue(result.contains("CSV upload successful"));
        ArgumentCaptor<List<Book>> captor = ArgumentCaptor.forClass(List.class);
        verify(bookrepo).saveAll(captor.capture());
        assertEquals(0, captor.getValue().size());  
    }

  

    
    

}
