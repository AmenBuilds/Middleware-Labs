package edu.campus.library.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record Book(Long id, String title, String author, String isbn, boolean
available) { }

