package cl.vitairos.publicaciones;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PublicacionEntrada(
    @NotBlank @Size(max = 100) String title,
    @NotBlank @Size(max = 1000) String body
) {}
