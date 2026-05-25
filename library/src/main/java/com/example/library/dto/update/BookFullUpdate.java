package com.example.library.dto.update;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookFullUpdate {

    @NotBlank(message = "El título es obligatorio")
    private String title;

    @NotBlank(message = "El autor es obligatorio")
    private String author;

    @NotBlank(message = "El ISBN es obligatorio")
    private String isbn;

    @NotNull(message = "El año de publicación es obligatorio")
    @Min(value = 1900, message = "El año de publicación debe ser mayor o igual a 1900")
    private Integer publicationYear;

    private String language;

    @NotNull(message = "La cantidad de páginas es obligatoria")
    @Min(value = 11, message = "El número de páginas debe ser mayor a 10")
    private Integer pages;

    @NotBlank(message = "El género es obligatorio")
    private String genre;
}
