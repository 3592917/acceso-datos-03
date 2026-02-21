package DAO;

import BBDD.Conexion;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import modelo.Equipo;

import java.sql.*;
import java.util.List;

public class EquipoDAO {

    public boolean insertarEquiposIniciales() {
        boolean result = false;
        EntityManager em = Conexion.getConexion();
        String[][] equipos = {
                {"Mercedes", "Alemania"},
                {"Red Bull", "Austria"},
                {"Ferrari", "Italia"},
                {"McLaren", "Reino Unido"},
                {"Alpine", "Francia"},
                {"Aston Martin", "Reino Unido"},
                {"Williams", "Reino Unido"},
                {"Haas", "Estados Unidos"},
                {"Alfa Romeo", "Suiza"}
        };

        try {
            em.getTransaction().begin();
            for (String[] datos : equipos) {
                Equipo equipo = new Equipo();
                equipo.setNombre(datos[0]);
                equipo.setPais(datos[1]);
                em.persist(equipo);
            }
            em.getTransaction().commit();
            result = true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.out.println("Error al insertar equipos iniciales: " + e.getMessage());
        } finally {
            em.close();
        }
        return result;
    }

    public Boolean insertarEquipo(String nombreEquipo, String pais) {
        EntityManager entityManager = Conexion.getConexion();

        try {
            entityManager.getTransaction().begin();
            Equipo equipo = new Equipo();
            equipo.setNombre(nombreEquipo);
            equipo.setPais(pais);
            entityManager.persist(equipo);
            entityManager.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            System.out.println("Error al insertar el equipo: " + e.getMessage());
            return false;
        } finally {
            entityManager.close();
        }
    }

    public Equipo buscarEquipoPorNombre(String nombre) {
        EntityManager entityManager = Conexion.getConexion();
        Equipo equipo = null;

        try {
            equipo = entityManager.createQuery("SELECT e FROM Equipo e WHERE LOWER(e.nombre) = :nombre", Equipo.class)
                    .setParameter("nombre", nombre)
                    .getSingleResult();
        } catch (NoResultException e1) {
            System.out.println("No se encontró un equipo con ese nombre");
        } finally {
            entityManager.close();
        }

        return equipo;
    }

    public boolean actualizarEquipo(Equipo equipo) {
        EntityManager entityManager = Conexion.getConexion();
        try {
            Equipo equipoExistente = entityManager.find(Equipo.class, equipo.getId());
            if (equipoExistente != null) {
                entityManager.getTransaction().begin();
                equipoExistente.setNombre(equipo.getNombre());
                equipoExistente.setPais(equipo.getPais());
                entityManager.merge(equipoExistente);
                entityManager.getTransaction().commit();
                return true;
            } else {
                return false;
            }
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            System.out.println("Error al actualizar el equipo: " + e.getMessage());
            return false;
        } finally {
            entityManager.close();
        }
    }

    public List<Equipo> listarEquipos() {

        EntityManager entityManager = Conexion.getConexion();
        String jpql = "SELECT e FROM Equipo e";
        return entityManager.createQuery(jpql, Equipo.class).getResultList();

    }

    public boolean eliminarEquipo(int id) {
        boolean eliminado = false;

        EntityManager em = Conexion.getConexion();
        try {
            em.getTransaction().begin();

            Equipo equipo = em.find(Equipo.class, id);

            if (equipo != null) {
                em.remove(equipo);
                eliminado = true;
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.out.println("Error al eliminar el equipo: " + e.getMessage());
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }

        return eliminado;

    }


}