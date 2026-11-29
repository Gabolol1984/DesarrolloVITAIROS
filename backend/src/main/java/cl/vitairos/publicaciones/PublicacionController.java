package cl.vitairos.publicaciones;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/posts")
class PublicacionController {
    private final PublicacionRepository repository;

    PublicacionController(PublicacionRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    List<Publicacion> listar(@RequestParam(name = "_limit", defaultValue = "20") @Min(1) @Max(100) int limite) {
        return repository.listar(limite);
    }

    @GetMapping("/{id}")
    ResponseEntity<Publicacion> buscar(@PathVariable int id) {
        return ResponseEntity.of(repository.buscar(id));
    }

    @PostMapping
    ResponseEntity<Publicacion> crear(@Valid @RequestBody PublicacionEntrada entrada) {
        var publicacion = repository.crear(entrada);
        var ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(publicacion.id()).toUri();
        return ResponseEntity.created(ubicacion).body(publicacion);
    }

    @PutMapping("/{id}")
    ResponseEntity<Publicacion> editar(@PathVariable int id, @Valid @RequestBody PublicacionEntrada entrada) {
        return ResponseEntity.of(repository.editar(id, entrada));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void eliminar(@PathVariable int id) {
        if (!repository.eliminar(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}
