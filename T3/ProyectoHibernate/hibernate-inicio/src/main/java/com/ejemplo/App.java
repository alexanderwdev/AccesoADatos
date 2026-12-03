package com.ejemplo;

import com.ejemplo.entidades.Capitulo;
import com.ejemplo.entidades.Libro;
import com.ejemplo.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import java.util.Objects;

/**
 * Ejecuta las pruebas de creación, consulta, modificación y borrado
 * de libros y capítulos utilizando Hibernate.
 *
 * @author Alexander Wheatley
 */
public class App {

    /**
     * Método principal que ejecuta las pruebas de los cuatro apartados
     * y cierra la conexión con Hibernate al finalizar.
     *
     * @param args argumentos recibidos al ejecutar el programa
     */
    public static void main(String[] args) {
        try {
            buscarLibroPorId(3);
            probarModificacionCorrecta();
            probarModificacionIncorrecta(20L);
            probarBorradoIncorrecto(3);
            buscarLibroPorId(3);
            comprobarBorrado(3, 10L, 11L, true);
            probarBorradoCorrecto(3);
            buscarLibroPorId(3);
            comprobarBorrado(3, 10L, 11L, false);
        } finally {
            HibernateUtil.shutdown();
        }
    }

    /**
     * Crea un libro con dos capítulos y comprueba el rollback de una
     * segunda transacción que falla debido a un identificador duplicado.
     */
    public static void crearLibroConCapitulos() {
        SessionFactory factory = HibernateUtil.getSessionFactory();
        Libro libro = new Libro(3, "Libro", 1990);
        Capitulo c1 = new Capitulo(10L, 1, "Introducción", 25, libro);
        Capitulo c2 = new Capitulo(11L, 2, "Variables", 30, libro);
        Session session = factory.openSession();
        Transaction t = null;
        try {
            t = session.beginTransaction();
            session.persist(libro);
            session.persist(c1);
            session.persist(c2);
            t.commit();
            System.out.println("Libro y capítulos guardados correctamente.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            if (t != null && t.isActive()) {
                t.rollback();
            }
        } finally {
            session.close();
        }

        Libro libro2 = new Libro(4, "Libro Error", 1990);
        Capitulo c3 = new Capitulo(12L, 1, "Introducción", 25, libro2);
        Capitulo c4 = new Capitulo(10L, 2, "Variables", 30, libro2);
        Session session2 = factory.openSession();
        Transaction t2 = null;
        try {
            t2 = session2.beginTransaction();
            session2.persist(libro2);
            session2.persist(c3);
            session2.persist(c4);
            t2.commit();
        } catch (Exception e) {
            System.out.println("Error en la segunda transacción: " + e.getMessage());
            if (t2 != null && t2.isActive()) {
                t2.rollback();
            }
        } finally {
            session2.close();
        }

        Session session3 = factory.openSession();
        try {
            Libro libroComprobar = session3.find(Libro.class, 4);
            Capitulo capituloComprobar = session3.find(Capitulo.class, 12L);
            Capitulo capituloOriginal = session3.find(Capitulo.class, 10L);
            System.out.println("\n----- COMPROBACIÓN DEL ROLLBACK -----");
            if (libroComprobar == null) {
                System.out.println("Correcto: el segundo libro no se ha guardado.");
            } else {
                System.out.println("Error: el segundo libro sí existe.");
            }
            if (capituloComprobar == null) {
                System.out.println("Correcto: el primer capítulo no se ha guardado.");
            } else {
                System.out.println("Error: el primer capítulo sí existe.");
            }
            if (capituloOriginal != null) {
                System.out.println("Correcto: el capítulo original sigue existiendo.");
            } else {
                System.out.println("Error: el capítulo original ha desaparecido.");
            }
        } finally {
            session3.close();
        }
    }

    /**
     * Crea un segundo libro con un capítulo para realizar pruebas
     * de modificación entre entidades de distintos libros.
     */
    public static void crearLibroAuxiliarParaPrueba() {
        SessionFactory factory = HibernateUtil.getSessionFactory();
        Session session = factory.openSession();
        Transaction t = null;
        try {
            Libro libro = new Libro(5, "Libro auxiliar", 2020);
            Capitulo capitulo = new Capitulo(20L, 1, "Capítulo auxiliar", 40, libro);
            t = session.beginTransaction();
            session.persist(libro);
            session.persist(capitulo);
            t.commit();
            System.out.println("Libro auxiliar creado correctamente.");
        } catch (Exception e) {
            System.out.println("Error al crear el libro auxiliar: " + e.getMessage());
            if (t != null && t.isActive()) {
                t.rollback();
            }
        } finally {
            session.close();
        }
    }

    /**
     * Busca un libro por su identificador y muestra sus datos
     * y los capítulos asociados.
     *
     * @param id identificador del libro que se quiere buscar
     */
    public static void buscarLibroPorId(Integer id) {
        SessionFactory factory = HibernateUtil.getSessionFactory();
        Session session = factory.openSession();
        try {
            Libro libroBuscado = session.find(Libro.class, id);
            if (libroBuscado != null) {
                System.out.println("\n----- CONSULTA DE LIBRO -----");
                System.out.println("Título: " + libroBuscado.getTitulo());
                System.out.println("Año: " + libroBuscado.getAnioPublicacion());
                for (Capitulo c : libroBuscado.getCapitulos()) {
                    System.out.println("Número del capítulo: " + c.getNumero());
                    System.out.println("Título del capítulo: " + c.getTitulo());
                }
            } else {
                System.out.println("No se ha encontrado el libro");
            }
        } finally {
            session.close();
        }
    }

    /**
     * Modifica el título de un libro y las páginas de uno de sus capítulos,
     * siempre que ambos existan y el capítulo pertenezca al libro indicado.
     *
     * @param idLibro identificador del libro
     * @param idCapitulo identificador del capítulo
     */
    public static void modificarLibroYCapitulo(Integer idLibro, long idCapitulo) {
        SessionFactory factory = HibernateUtil.getSessionFactory();
        Session session = factory.openSession();
        Transaction t = null;
        try {
            t = session.beginTransaction();
            Libro libroBuscado = session.find(Libro.class, idLibro);
            Capitulo capituloBuscado = session.find(Capitulo.class, idCapitulo);
            if (libroBuscado == null || capituloBuscado == null) {
                System.out.println("El libro o el capítulo no existe.");
                t.rollback();
            } else if (Objects.equals(capituloBuscado.getLibro().getId(), libroBuscado.getId())) {
                libroBuscado.setTitulo("Titulo Prueba");
                capituloBuscado.setPaginas(67);
                t.commit();
                System.out.println("Libro y capítulo modificados correctamente.");
            } else {
                System.out.println("El capítulo no pertenece al libro indicado.");
                t.rollback();
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            if (t != null && t.isActive()) {
                t.rollback();
            }
        } finally {
            session.close();
        }
    }

    /**
     * Realiza una modificación válida y comprueba que los cambios
     * se han guardado correctamente.
     */
    public static void probarModificacionCorrecta() {
        modificarLibroYCapitulo(3, 10L);
        SessionFactory factory = HibernateUtil.getSessionFactory();
        Session session = factory.openSession();
        try {
            Libro libro = session.find(Libro.class, 3);
            Capitulo capitulo = session.find(Capitulo.class, 10L);
            System.out.println("\n----- MODIFICACIÓN CORRECTA -----");
            if (libro != null && capitulo != null) {
                System.out.println("Título del libro: " + libro.getTitulo());
                System.out.println("Páginas del capítulo: " + capitulo.getPaginas());
            } else {
                System.out.println("No se han encontrado las entidades.");
            }
        } finally {
            session.close();
        }
    }

    /**
     * Intenta modificar un capítulo que pertenece a otro libro
     * y comprueba que los datos originales no han cambiado.
     *
     * @param idCapituloOtroLibro identificador del capítulo de otro libro
     */
    public static void probarModificacionIncorrecta(long idCapituloOtroLibro) {
        SessionFactory factory = HibernateUtil.getSessionFactory();
        String tituloOriginal;
        Integer paginasOriginales;
        Session session1 = factory.openSession();
        try {
            Libro libro = session1.find(Libro.class, 3);
            Capitulo capitulo = session1.find(Capitulo.class, idCapituloOtroLibro);
            if (libro == null || capitulo == null) {
                System.out.println("No se ha encontrado el libro o el capítulo.");
                return;
            }
            tituloOriginal = libro.getTitulo();
            paginasOriginales = capitulo.getPaginas();
        } finally {
            session1.close();
        }

        modificarLibroYCapitulo(3, idCapituloOtroLibro);
        Session session2 = factory.openSession();
        try {
            Libro libro = session2.find(Libro.class, 3);
            Capitulo capitulo = session2.find(Capitulo.class, idCapituloOtroLibro);
            System.out.println("\n----- MODIFICACIÓN INCORRECTA -----");
            System.out.println("Título original: " + tituloOriginal);
            System.out.println("Título actual: " + libro.getTitulo());
            System.out.println("Páginas originales: " + paginasOriginales);
            System.out.println("Páginas actuales: " + capitulo.getPaginas());
        } finally {
            session2.close();
        }
    }

    /**
     * Intenta borrar un libro sin eliminar previamente sus capítulos
     * y comprueba el error producido por la clave ajena.
     *
     * @param id identificador del libro que se quiere borrar
     */
    public static void probarBorradoIncorrecto(Integer id) {
        SessionFactory factory = HibernateUtil.getSessionFactory();
        Session session = factory.openSession();
        Transaction t = null;
        try {
            t = session.beginTransaction();
            Libro libroBuscado = session.find(Libro.class, id);
            if (libroBuscado != null) {
                session.remove(libroBuscado);
                t.commit();
                System.out.println("ATENCIÓN: el libro se ha borrado sin eliminar sus capítulos.");
            } else {
                System.out.println("No se ha encontrado el libro.");
                t.rollback();
            }
        } catch (Exception e) {
            System.out.println("Correcto: no se puede borrar el libro porque tiene capítulos asociados.");
            System.out.println("Error: " + e.getMessage());
            if (t != null && t.isActive()) {
                t.rollback();
            }
        } finally {
            session.close();
        }
    }

    /**
     * Elimina primero todos los capítulos de un libro y después
     * elimina el propio libro dentro de una transacción.
     *
     * @param id identificador del libro que se quiere borrar
     */
    public static void probarBorradoCorrecto(Integer id) {
        SessionFactory factory = HibernateUtil.getSessionFactory();
        Session session = factory.openSession();
        Transaction t = null;
        try {
            t = session.beginTransaction();
            Libro libroBuscado = session.find(Libro.class, id);
            if (libroBuscado != null) {
                for (Capitulo c : libroBuscado.getCapitulos()) {
                    session.remove(c);
                }
                session.remove(libroBuscado);
                t.commit();
                System.out.println("Libro y capítulos eliminados correctamente.");
            } else {
                System.out.println("No se ha encontrado el libro.");
                t.rollback();
            }
        } catch (Exception e) {
            System.out.println("Error al borrar: " + e.getMessage());
            if (t != null && t.isActive()) {
                t.rollback();
            }
        } finally {
            session.close();
        }
    }

    /**
     * Comprueba si un libro y sus dos capítulos siguen existiendo
     * o si han sido eliminados correctamente.
     *
     * @param idLibro identificador del libro
     * @param idCapitulo1 identificador del primer capítulo
     * @param idCapitulo2 identificador del segundo capítulo
     * @param debenExistir indica si las entidades deben seguir existiendo
     */
    public static void comprobarBorrado(Integer idLibro, long idCapitulo1, long idCapitulo2, boolean debenExistir) {
        SessionFactory factory = HibernateUtil.getSessionFactory();
        Session session = factory.openSession();
        try {
            Libro libro = session.find(Libro.class, idLibro);
            Capitulo c1 = session.find(Capitulo.class, idCapitulo1);
            Capitulo c2 = session.find(Capitulo.class, idCapitulo2);
            System.out.println("\n----- COMPROBACIÓN DEL BORRADO -----");
            boolean existenTodos = libro != null && c1 != null && c2 != null;
            boolean noExisteNinguno = libro == null && c1 == null && c2 == null;
            if (debenExistir && existenTodos) {
                System.out.println("Correcto: el libro y sus capítulos siguen existiendo.");
            } else if (!debenExistir && noExisteNinguno) {
                System.out.println("Correcto: el libro y sus capítulos han sido eliminados.");
            } else {
                System.out.println("Error: el resultado del borrado no es el esperado.");
                System.out.println("Libro existe: " + (libro != null));
                System.out.println("Capítulo 1 existe: " + (c1 != null));
                System.out.println("Capítulo 2 existe: " + (c2 != null));
            }
        } finally {
            session.close();
        }
    }
}