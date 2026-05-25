package com.example.library.service.impl;

import com.example.library.dto.request.BookRequest;
import com.example.library.dto.response.BookResponse;
import com.example.library.dto.update.BookUpdate;
import com.example.library.dto.update.BookFullUpdate;
import com.example.library.entity.Book;
import com.example.library.exception.BookNotFoundException;
import com.example.library.exception.DuplicateIsbnException;
import com.example.library.exception.InvalidBookDataException;
import com.example.library.repository.BookRepository;
import com.example.library.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Year;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    @Override
    public BookResponse createBook(BookRequest bookRequest) {
        validateBookRequest(bookRequest);

        if (bookRepository.existsByIsbn(bookRequest.getIsbn())) {
            throw new DuplicateIsbnException("Book with ISBN already exists");
        }

        Book book = Book.builder()
                .title(bookRequest.getTitle())
                .author(bookRequest.getAuthor())
                .isbn(bookRequest.getIsbn())
                .publicationYear(bookRequest.getPublicationYear())
                .language(bookRequest.getLanguage())
                .pages(bookRequest.getPages())
                .genre(bookRequest.getGenre())
                .build();

        Book savedBook = bookRepository.save(book);

        return mapToResponseDTO(savedBook);
    }

    @Override
    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public BookResponse getBookByIsbn(String isbn) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException("Book with ISBN " + isbn + " not found"));

        return mapToResponseDTO(book);
    }

    @Override
    public List<BookResponse> getBooksByAuthor(String author) {
        return bookRepository.findByAuthorIgnoreCase(author)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookResponse> getBooksByLanguage(String language) {
        return bookRepository.findByLanguageIgnoreCase(language)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookResponse> getBooksByGenre(String genre) {
        return bookRepository.findByGenreIgnoreCase(genre)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookResponse> getBooksByPageRange(Integer minPages, Integer maxPages) {
        return bookRepository.findByPagesBetween(minPages, maxPages)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public BookResponse updateBook(UUID id, BookUpdate request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Book with ID " + id + " not found"));

        validateTitle(request.getTitle());

        book.setTitle(request.getTitle());
        book.setLanguage(request.getLanguage());

        Book updatedBook = bookRepository.save(book);

        return mapToResponseDTO(updatedBook);
    }

    @Override
    public BookResponse fullUpdateBook(UUID id, BookFullUpdate request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Book with ID " + id + " not found"));

        validateTitle(request.getTitle());
        validatePublicationYear(request.getPublicationYear());
        validatePages(request.getPages());

        if (!book.getIsbn().equals(request.getIsbn()) && bookRepository.existsByIsbn(request.getIsbn())) {
            throw new DuplicateIsbnException("Book with ISBN already exists");
        }

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setPublicationYear(request.getPublicationYear());
        book.setLanguage(request.getLanguage());
        book.setPages(request.getPages());
        book.setGenre(request.getGenre());

        Book updatedBook = bookRepository.save(book);

        return mapToResponseDTO(updatedBook);
    }

    @Override
    public void deleteBook(UUID id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Book with ID " + id + " not found"));

        bookRepository.delete(book);
    }

    private void validateBookRequest(BookRequest bookRequest) {
        validateTitle(bookRequest.getTitle());
        validatePublicationYear(bookRequest.getPublicationYear());
        validatePages(bookRequest.getPages());
    }

    private void validateTitle(String title) {
        if (title.matches("\\d+")) {
            throw new InvalidBookDataException("Book title cannot contain only numbers");
        }
    }

    private void validatePublicationYear(Integer publicationYear) {
        int currentYear = Year.now().getValue();

        if (publicationYear > currentYear) {
            throw new InvalidBookDataException("Publication year cannot be greater than current year");
        }

        if (publicationYear < 1900) {
            throw new InvalidBookDataException("Publication year cannot be less than 1900");
        }
    }

    private void validatePages(Integer pages) {
        if (pages <= 10) {
            throw new InvalidBookDataException("Pages must be greater than 10");
        }
    }

    private BookResponse mapToResponseDTO(Book book) {
        return BookResponse.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .isbn(book.getIsbn())
                .publicationYear(book.getPublicationYear())
                .language(book.getLanguage())
                .pages(book.getPages())
                .genre(book.getGenre())
                .build();
    }
}