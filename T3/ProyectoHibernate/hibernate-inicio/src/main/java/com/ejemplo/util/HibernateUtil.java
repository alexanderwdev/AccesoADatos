package com.ejemplo.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Proporciona la configuración y gestión de las sesiones de Hibernate.
 *
 * @author Alexander Wheatley
 */
public class HibernateUtil {
    private static final SessionFactory sessionFactory = new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();

    /**
     * Obtiene la fábrica de sesiones de Hibernate.
     *
     * @return fábrica de sesiones
     */
    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    /**
     * Cierra la fábrica de sesiones de Hibernate.
     */
    public static void shutdown() {
        sessionFactory.close();
    }
}