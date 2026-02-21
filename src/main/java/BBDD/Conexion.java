package BBDD;

import DAO.EquipoDAO;
import DAO.PilotoDAO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;


public class Conexion {

    private static EntityManagerFactory entityManagerFactory = null;

    public static EntityManager getConexion() {
        if (entityManagerFactory == null) {
            entityManagerFactory = Persistence.createEntityManagerFactory("sqlite-unit");
        }
        return entityManagerFactory.createEntityManager();
    }

    public static void cerrarConexionFactoria() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
    }

    public void crearTablas() {
        EquipoDAO equipoDAO = new EquipoDAO();
        PilotoDAO pilotoDAO = new PilotoDAO();

        EntityManager em = getConexion();
        em.getTransaction().begin();
        em.createNativeQuery("CREATE TABLE IF NOT EXISTS Equipo (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nombre TEXT NOT NULL UNIQUE, " +
                "pais TEXT NOT NULL)").executeUpdate();
        em.createNativeQuery("CREATE TABLE IF NOT EXISTS Piloto (" +
                "dni TEXT PRIMARY KEY, " +
                "nombre TEXT NOT NULL, " +
                "edad INTEGER NOT NULL, " +
                "nacionalidad TEXT NOT NULL, " +
                "equipo_id INTEGER NOT NULL, " +
                "FOREIGN KEY (equipo_id) " +
                "REFERENCES Equipo(id) " +
                "ON UPDATE CASCADE " +
                "ON DELETE CASCADE)").executeUpdate();
        em.getTransaction().commit();
        em.close();

        em = getConexion();
        em.getTransaction().begin();

        long countEquipos = ((Number) em.createNativeQuery("SELECT COUNT(*) FROM Equipo").getSingleResult()).longValue();
        long countPilotos = ((Number) em.createNativeQuery("SELECT COUNT(*) FROM Piloto").getSingleResult()).longValue();

        em.getTransaction().commit();
        em.close();

        if (countEquipos == 0 && countPilotos == 0) {
            boolean insercionEquipos = equipoDAO.insertarEquiposIniciales();
            boolean insercionPilotos = pilotoDAO.insertarPilotosIniciales();
            if (insercionEquipos && insercionPilotos) {
                System.out.println("Datos iniciales insertados correctamente");
            }
        }
    }
}


