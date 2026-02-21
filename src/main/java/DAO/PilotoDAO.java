package DAO;

import BBDD.Conexion;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;
import modelo.Equipo;
import modelo.Piloto;

import java.util.List;

public class PilotoDAO {

    public boolean insertarPilotosIniciales() {
        boolean result = false;
        EntityManager em = Conexion.getConexion();
        // {dni, nombre, edad, nacionalidad, nombreEquipo}
        Object[][] pilotos = {
                {"12345678A", "Lewis Hamilton", 39, "Británico", "Mercedes"},
                {"23456789B", "George Russell", 26, "Británico", "Mercedes"},
                {"34567890C", "Max Verstappen", 26, "Neerlandés", "Red Bull"},
                {"45678901D", "Sergio Pérez", 34, "Mexicano", "Red Bull"},
                {"56789012E", "Charles Leclerc", 26, "Monegasco", "Ferrari"},
                {"67890123F", "Carlos Sainz", 29, "Español", "Ferrari"},
                {"78901234G", "Lando Norris", 24, "Británico", "McLaren"},
                {"89012345H", "Oscar Piastri", 23, "Australiano", "McLaren"},
                {"90123456I", "Esteban Ocon", 27, "Francés", "Alpine"},
                {"01234567J", "Pierre Gasly", 28, "Francés", "Alpine"},
                {"11223344K", "Fernando Alonso", 42, "Español", "Aston Martin"},
                {"22334455L", "Lance Stroll", 25, "Canadiense", "Aston Martin"},
                {"33445566M", "Alexander Albon", 28, "Tailandés", "Williams"},
                {"44556677N", "Logan Sargeant", 23, "Estadounidense", "Williams"},
                {"55667788O", "Kevin Magnussen", 31, "Danés", "Haas"},
                {"66778899P", "Nico Hülkenberg", 36, "Alemán", "Haas"},
                {"77889900Q", "Valtteri Bottas", 34, "Finlandés", "Alfa Romeo"},
                {"88990011R", "Guanyu Zhou", 25, "Chino", "Alfa Romeo"}
        };

        try {
            em.getTransaction().begin();
            for (Object[] datos : pilotos) {
                Equipo equipo = em.createQuery("SELECT e FROM Equipo e WHERE e.nombre = :nombre", Equipo.class)
                        .setParameter("nombre", datos[4])
                        .getSingleResult();
                Piloto piloto = new Piloto(
                        (String) datos[0],
                        (String) datos[1],
                        (int) datos[2],
                        (String) datos[3],
                        equipo
                );
                em.persist(piloto);
            }
            em.getTransaction().commit();
            result = true;
            System.out.println("Pilotos iniciales insertados correctamente.");
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.out.println("Error al insertar pilotos iniciales: " + e.getMessage());
        } finally {
            em.close();
        }
        return result;
    }

    public Boolean insertarPiloto(Piloto piloto) {
        boolean resultado = false;
        EntityManager entityManager = Conexion.getConexion();
        try {
            entityManager.getTransaction().begin();
            entityManager.persist(piloto);
            entityManager.getTransaction().commit();
            resultado = true;
        } catch (PersistenceException e) {
            System.out.println("Error: ya existe un piloto con ese DNI");
            entityManager.getTransaction().rollback();
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            return false;
        } finally {
            entityManager.close();
        }
        return resultado;
    }

    public boolean actualizarPiloto(Piloto piloto) {
        EntityManager entityManager = Conexion.getConexion();
        try {
            entityManager.getTransaction().begin();
            // merge actualiza si ya existe, inserta si no
            entityManager.merge(piloto);

            entityManager.getTransaction().commit();
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            System.out.println("Error al actualizar el piloto: " + e.getMessage());
            return false;
        } finally {
            entityManager.close();
        }
        return false;
    }

    public boolean pilotoExiste(String dni) {
        EntityManager entityManager = Conexion.getConexion();
        boolean existe = false;
        try {
            Piloto piloto = entityManager.find(Piloto.class, dni);
            if (piloto != null) {
                existe = true;
            }
        } catch (Exception e) {
            System.out.println("Error al comprobar la existencia del piloto: " + e.getMessage());
        } finally {
            entityManager.close();
        }
        return existe;
    }

    public List<Piloto> mostrarPilotos() {
        EntityManager entityManager = Conexion.getConexion();

        String jpql = "SELECT p FROM Piloto p";

        return entityManager.createQuery(jpql, Piloto.class).getResultList();
    }


    public List<Piloto> mostrarPilotosPorEquipo(int equipo) {
        EntityManager entityManager = Conexion.getConexion();

        String jpql = "SELECT c FROM Piloto c where equipo.id = :equipo";
        TypedQuery<Piloto> query = entityManager.createQuery(jpql, Piloto.class);
        query.setParameter("equipo", equipo);
        List<Piloto> pilotos = query.getResultList();
        entityManager.close();

        return pilotos;
    }

    public boolean eliminarPiloto(String dni) {
        boolean eliminado = false;
        EntityManager em = Conexion.getConexion();
        try {
            em.getTransaction().begin();

            Piloto p = em.find(Piloto.class, dni);

            if (p != null) {
                em.remove(p);
                eliminado = true;
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.out.println("Error al eliminar el piloto: " + e.getMessage());
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
        return eliminado;
    }
}
