package cl.vitairos.publicaciones;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
class PublicacionRepository {
    private static final RowMapper<Publicacion> MAPA = (fila, indice) ->
            new Publicacion(fila.getInt("id"), fila.getString("titulo"), fila.getString("cuerpo"));

    private final JdbcClient db;

    PublicacionRepository(JdbcClient db) {
        this.db = db;
    }

    List<Publicacion> listar(int limite) {
        return db.sql("SELECT id, titulo, cuerpo FROM publicaciones ORDER BY id DESC LIMIT :limite")
                .param("limite", limite).query(MAPA).list();
    }

    Optional<Publicacion> buscar(int id) {
        return db.sql("SELECT id, titulo, cuerpo FROM publicaciones WHERE id = :id")
                .param("id", id).query(MAPA).optional();
    }

    Publicacion crear(PublicacionEntrada entrada) {
        var clave = new GeneratedKeyHolder();
        db.sql("INSERT INTO publicaciones(titulo, cuerpo) VALUES (:titulo, :cuerpo)")
                .params(Map.of("titulo", entrada.title().strip(), "cuerpo", entrada.body().strip()))
                .update(clave, "id");
        return publicada(clave.getKeyAs(Integer.class), entrada);
    }

    Optional<Publicacion> editar(int id, PublicacionEntrada entrada) {
        int modificadas = db.sql("UPDATE publicaciones SET titulo = :titulo, cuerpo = :cuerpo WHERE id = :id")
                .params(Map.of("id", id, "titulo", entrada.title().strip(), "cuerpo", entrada.body().strip()))
                .update();
        return modificadas == 0 ? Optional.empty() : Optional.of(publicada(id, entrada));
    }

    boolean eliminar(int id) {
        return db.sql("DELETE FROM publicaciones WHERE id = :id").param("id", id).update() > 0;
    }

    private static Publicacion publicada(int id, PublicacionEntrada entrada) {
        return new Publicacion(id, entrada.title().strip(), entrada.body().strip());
    }
}
