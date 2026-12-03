package com.ejemplo;

import com.ejemplo.entidades.Capitulo;
import com.ejemplo.entidades.Libro;
import com.ejemplo.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.Objects;

public class App {
    public static void main(String[] args) {
        // APARTADO 1
        // Ejecutar solamente la primera vez para crear los datos.
        crearLibroConCapitulos();

        // APARTADO 2
        buscarLibroPorId(3);

        // APARTADO 3: modificación correcta
        probarModificacionCorrecta();

        // APARTADO 3: modificación incorrecta
        probarModificacionIncorrecta(20L);

        HibernateUtil.shutdown();
    }

    // APARTADO 3: MODIFICAR LIBRO Y CAPÍTULO
    public static void modificarLibroYCapitulo(Integer idLibro, long idCapitulo) {
        SessionFactory factory = HibernateUtil.getSessionFactory();
        Session session = factory.openSession();

        Transaction t = null;

        try {
            Libro libroBuscado = session.find(Libro.class, idLibro);
            Capitulo capituloBuscado = session.find(Capitulo.class, idCapitulo);

            if (libroBuscado == null || capituloBuscado == null) {
                System.out.println("El libro o el capítulo que has intentado modificar no existe");
            } else if (Objects.equals(capituloBuscado.getLibro().getId(), libroBuscado.getId())) {
                t = session.beginTransaction();

                libroBuscado.setTitulo("Titulo Prueba");
                capituloBuscado.setPaginas(67);

                t.commit();

                System.out.println("Libro y capítulo modificados correctamente.");
            } else {
                System.out.println("El capítulo buscado no pertenece al libro indicado");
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

    // APARTADO 3: PRUEBA DE MODIFICACIÓN CORRECTA
    public static void probarModificacionCorrecta() {
        // Intentamos modificar el libro 3 y el capítulo 10
        modificarLibroYCapitulo(3, 10L);

        // Comprobamos los cambios desde otra sesión
        SessionFactory factory = HibernateUtil.getSessionFactory();
        Session session = factory.openSession();

        try {
            Libro libro = session.find(Libro.class, 3);
            Capitulo capitulo = session.find(Capitulo.class, 10L);

            System.out.println("\nCOMPROBACIÓN MODIFICACIÓN CORRECTA");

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

    // APARTADO 3: PRUEBA DE MODIFICACIÓN INCORRECTA
    public static void probarModificacionIncorrecta(long idCapituloOtroLibro) {
        SessionFactory factory = HibernateUtil.getSessionFactory();

        String tituloOriginal;
        Integer paginasOriginales;

        // Primera sesión: guardamos los valores originales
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

        // Intentamos modificar un capítulo que pertenece a otro libro
        modificarLibroYCapitulo(3, idCapituloOtroLibro);

        // Segunda sesión: comprobamos que nada ha cambiado
        Session session2 = factory.openSession();

        try {
            Libro libro = session2.find(Libro.class, 3);
            Capitulo capitulo = session2.find(Capitulo.class, idCapituloOtroLibro);

            System.out.println("\nCOMPROBACIÓN MODIFICACIÓN INCORRECTA");

            System.out.println("Título original: " + tituloOriginal);
            System.out.println("Título actual: " + libro.getTitulo());

            System.out.println("Páginas originales: " + paginasOriginales);
            System.out.println("Páginas actuales: " + capitulo.getPaginas());
        } finally {
            session2.close();
        }
    }

    // APARTADO 2: CONSULTAR LIBRO POR ID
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

    // APARTADO 1: DAR DE ALTA UN LIBRO CON DOS CAPÍTULOS
    public static void crearLibroConCapitulos() {
        SessionFactory factory = HibernateUtil.getSessionFactory();

        // PRIMERA PARTE: TRANSACCIÓN SIN ERRORES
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

            System.out.println("Primer libro y sus capítulos guardados correctamente.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            if (t != null && t.isActive()) {
                t.rollback();
            }
        } finally {
            session.close();
        }

        // SEGUNDA PARTE: TRANSACCIÓN QUE PROVOCA UN ERROR
        Libro libro2 = new Libro(4, "Libro Error", 1990);
        Capitulo c3 = new Capitulo(12L, 1, "Introducción", 25, libro2);

        // El ID 10 ya existe: provocará el error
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

        // COMPROBACIÓN DEL ROLLBACK DESDE OTRA SESIÓN
        Session session3 = factory.openSession();

        try {
            Libro libroComprobar = session3.find(Libro.class, 4);
            Capitulo capituloComprobar = session3.find(Capitulo.class, 12L);
            Capitulo capituloOriginal = session3.find(Capitulo.class, 10L);

            System.out.println("\nCOMPROBACIÓN DEL ROLLBACK");

            if (libroComprobar == null) {
                System.out.println("Correcto: el segundo libro no se ha guardado.");
            } else {
                System.out.println("Error: el segundo libro sí existe.");
            }

            if (capituloComprobar == null) {
                System.out.println("Correcto: el primer capítulo del segundo libro no se ha guardado.");
            } else {
                System.out.println("Error: el primer capítulo del segundo libro sí existe.");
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
}