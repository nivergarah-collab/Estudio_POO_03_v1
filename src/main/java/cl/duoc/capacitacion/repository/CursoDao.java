package cl.duoc.capacitacion.repository;

import cl.duoc.capacitacion.model.Curso;
import java.util.List;

public interface CursoDao<T extends Curso> {
    List<T> leer();
    void guardar(List<T> cursos);
}
