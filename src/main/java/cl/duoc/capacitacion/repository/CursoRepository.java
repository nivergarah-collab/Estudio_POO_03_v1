package cl.duoc.capacitacion.repository;

import cl.duoc.capacitacion.model.Curso;
import cl.duoc.capacitacion.model.CursoCertificado;
import cl.duoc.capacitacion.model.CursoLibre;

import java.util.ArrayList;
import java.util.List;

public class CursoRepository {
    public static final String ARCHIVO_CURSOS_CERTIFICADOS = "cursos_certificados.json";
    public static final String ARCHIVO_CURSOS_LIBRES = "cursos_libres.json";

    private final CursoDao<CursoCertificado> cursosCertificadosDao;
    private final CursoDao<CursoLibre> cursosLibresDao;
    private final List<CursoCertificado> cursosCertificados = new ArrayList<>();
    private final List<CursoLibre> cursosLibres = new ArrayList<>();

    public CursoRepository(){
        this(new GsonCursoDao<>(ARCHIVO_CURSOS_CERTIFICADOS, CursoCertificado.class),new GsonCursoDao<>(ARCHIVO_CURSOS_LIBRES, CursoLibre.class));
    }

    public CursoRepository(CursoDao<CursoCertificado> cursosCertificadosDao, CursoDao<CursoLibre> cursosLibresDao){
        this.cursosCertificadosDao = cursosCertificadosDao;
        this.cursosLibresDao = cursosLibresDao;
    }

    public void cargar(){
        List<CursoCertificado> leidosCursosCertificados = this.cursosCertificadosDao.leer();
        List<CursoLibre> leidosCursosLibres = this.cursosLibresDao.leer();
        this.cursosCertificados.clear();
        this.cursosCertificados.addAll(leidosCursosCertificados);
        this.cursosLibres.clear();
        this.cursosLibres.addAll(leidosCursosLibres);
    }

    public List<Curso> listar(){
        List<Curso> todos = new ArrayList<>(this.cursosCertificados);
        todos.addAll(this.cursosLibres);

        return todos;
    }

    public void registrar(Curso curso){
        if(curso instanceof CursoCertificado cursoCertificado){
            this.cursosCertificados.add(cursoCertificado);
            try{
                cursosCertificadosDao.guardar(this.cursosCertificados);
            }catch(PersistenciaException e){
                this.cursosCertificados.remove(cursosCertificados.size()-1);
                throw e;
            }
        } else if (curso instanceof CursoLibre cursoLibre) {
            this.cursosLibres.add(cursoLibre);
            try{
                cursosLibresDao.guardar(this.cursosLibres);
            }catch(PersistenciaException e){
                this.cursosLibres.remove(cursosLibres.size()-1);
                throw e;
            }

        }else{
            throw new IllegalArgumentException("Tipo de curso no soportado");
        }
    }

    public boolean eliminar(Curso curso){
        if(curso instanceof CursoCertificado){
            return this.eliminarDe(cursosCertificados,cursosCertificadosDao,curso);
        } else if (curso instanceof CursoLibre) {
            return this.eliminarDe(cursosLibres,cursosLibresDao,curso);
        }
        return false;
    }

    private <T extends Curso> boolean eliminarDe(List<T> lista,CursoDao<T> dao,Curso curso){
        int posicion = indiceDe(lista, curso);
        if(posicion < 0){
            return false;
        }
        T eliminado = lista.remove(posicion);
        try{
            dao.guardar(lista);
        }catch (PersistenciaException e){
            lista.add(posicion, eliminado);
            throw e;
        }
        return true;
    }

    private static int indiceDe(List<? extends Curso> lista, Curso curso){
        for(int i = 0; i < lista.size(); i++){
            if(lista.get(i) == curso){
                return i;
            }
        }
        return -1;
    }

}
