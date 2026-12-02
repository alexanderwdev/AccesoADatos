package com.ejemplo;

import com.ejemplo.entidades.Libro;
import com.ejemplo.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

public class App {
    public static void main(String[] args) {
        SessionFactory factory = HibernateUtil.getSessionFactory();
        Integer id = 2;
        try (Session session = factory.openSession()) {
            Libro libro = session.find(Libro.class, id);
            if (libro != null) {
                System.out.println("Libro encontrado: " + libro.getTitulo() + " (" + libro.getAnioPublicacion() + ")");
            } else {
                System.out.println("Libro no encontrado");
            }
        } finally {
            HibernateUtil.shutdown();
        }
    }
}