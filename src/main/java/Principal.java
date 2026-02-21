import BBDD.Conexion;
import DAO.EquipoDAO;
import DAO.PilotoDAO;
import modelo.Equipo;
import modelo.Piloto;
import java.util.Scanner;

public class Principal {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        new Conexion().crearTablas();

        System.out.println("Bienvenid@");
        int opcion = 0;
        while (opcion != 10) {
            mostrarMenu();
            opcion = sc.nextInt();
            manejarOpcion(opcion);
        }
        Conexion.cerrarConexionFactoria();
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("Elige una opción ");
        System.out.println("1. Listar equipos");
        System.out.println("2. Insertar nuevo piloto");
        System.out.println("3. Actualizar piloto");
        System.out.println("4. Eliminar piloto");
        System.out.println("5. Insertar nuevo equipo");
        System.out.println("6. Actualizar equipo");
        System.out.println("7. Eliminar equipo");
        System.out.println("8. Mostrar pilotos de un equipo");
        System.out.println("9. Mostrar todos los pilotos");
        System.out.println("10. Salir");
    }

    private static void manejarOpcion(Integer opcion) {

        EquipoDAO equipoDAO = new EquipoDAO();
        PilotoDAO pilotoDAO = new PilotoDAO();

        Scanner sc = new Scanner(System.in);
        switch (opcion) {
            case 1 ->
                // 1. Listar equipos
                    System.out.println(equipoDAO.listarEquipos());

            case 2 -> {
                // 2. Insertar nuevo piloto
                System.out.println("Introduzca el DNI del nuevo piloto:");
                String dniPiloto = sc.nextLine();
                boolean pilotoExiste = pilotoDAO.pilotoExiste(dniPiloto);

                if (!pilotoExiste) {
                    System.out.println("Introduzca el nombre del nuevo piloto:");
                    String nombrePiloto = sc.nextLine();
                    System.out.println("Introduce su nacionalidad: ");
                    String nacionalidad = sc.nextLine();
                    System.out.println("Introduce su edad: ");
                    int edad = sc.nextInt();
                    sc.nextLine();

                    String nombreEquipo;

                    Equipo equipoEncontrado = null;
                    while (equipoEncontrado == null) {
                        System.out.println("Introduzca el nombre de un equipo existente para el nuevo piloto:");
                        nombreEquipo = sc.nextLine();
                        equipoEncontrado = equipoDAO.buscarEquipoPorNombre(nombreEquipo);
                    }

                    boolean insercionOK = pilotoDAO.insertarPiloto(new Piloto(dniPiloto, nombrePiloto, edad, nacionalidad, equipoEncontrado));
                    if (insercionOK) {
                        System.out.println("Piloto insertado correctamente.");
                    } else {
                        System.out.println("Error al insertar el piloto.");
                    }
                } else {
                    System.out.println("Ya existe un piloto con ese DNI.");
                }
            }
            case 3 -> {
                // 3. Actualizar piloto
                System.out.println("Introduzca el DNI del piloto que desea actualizar:");
                String dniPiloto = sc.nextLine();
                boolean pilotoExiste = pilotoDAO.pilotoExiste(dniPiloto);
                if (pilotoExiste) {
                    System.out.println("Introduzca el nuevo nombre del piloto:");
                    String nuevoNombre = sc.nextLine();
                    System.out.println("Introduce su nacionalidad: ");
                    String nacionalidad = sc.nextLine();
                    System.out.println("Introduce su edad: ");
                    int edad = sc.nextInt();
                    sc.nextLine();
                    String nuevoEquipoNombre;
                    Equipo nuevoEquipo = null;
                    while (nuevoEquipo == null) {
                        System.out.println("Introduzca el nuevo nombre de un equipo existente:");
                        nuevoEquipoNombre = sc.nextLine();
                        nuevoEquipo = equipoDAO.buscarEquipoPorNombre(nuevoEquipoNombre);
                        if (nuevoEquipo != null) {
                            boolean pilotoActualizado = pilotoDAO.actualizarPiloto(new Piloto(dniPiloto, nuevoNombre, edad, nacionalidad, nuevoEquipo));
                            if (pilotoActualizado) {
                                System.out.println("Piloto actualizado correctamente.");
                            }
                        }
                    }
                } else {
                    System.out.println("No se ha encontrado un piloto registrado con ese DNI");
                }
            }

            case 4 -> {
                // 4. Eliminar piloto
                System.out.println("Introduzca el DNI del piloto que desea eliminar:");
                String dniPiloto = sc.nextLine();
                boolean pilotoEliminado = pilotoDAO.eliminarPiloto(dniPiloto);
                if (pilotoEliminado) {
                    System.out.println("Piloto eliminado correctamente.");
                } else {
                    System.out.println("No se ha encontrado un piloto registrado con ese DNI");
                }
            }
            case 5 -> {
                // 5. Insertar nuevo equipo
                System.out.println("Introduzca el nombre del nuevo equipo:");
                String nombreEquipo = sc.nextLine();
                System.out.println("Introduzca el país del nuevo equipo:");
                String pais = sc.nextLine();
                boolean equipoInsertado = equipoDAO.insertarEquipo(nombreEquipo, pais);
                if (equipoInsertado) {
                    System.out.println("Equipo insertado correctamente.");
                } else {
                    System.out.println("Error al insertar el equipo.");
                }

            }
            case 6 -> {
                // 6. Actualizar equipo
                System.out.println("Introduzca el nombre del equipo que desea actualizar");
                String nombreEquipo = sc.nextLine();
                try {
                    Equipo equipoEncontrado = equipoDAO.buscarEquipoPorNombre(nombreEquipo);
                    if (equipoEncontrado != null) {
                        System.out.println("Introduzca el nuevo nombre para el equipo");
                        String nuevoNombre = sc.nextLine();
                        System.out.println("Introduzca el país del nuevo equipo:");
                        String pais = sc.nextLine();
                        boolean equipoActualizado = equipoDAO.actualizarEquipo(new Equipo(equipoEncontrado.getId(), nuevoNombre, pais));
                        if (equipoActualizado) {
                            System.out.println("Equipo actualizado correctamente.");
                        }
                    } else {
                        System.out.println("No se ha encontrado un equipo registrado con ese nombre");
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
            case 7 -> {
                // 7. Eliminar equipo
                System.out.println("Introduzca el nombre del equipo que desea eliminar:");
                String nombreEquipo = sc.nextLine();
                Equipo equipoEncontrado = equipoDAO.buscarEquipoPorNombre(nombreEquipo);
                if (equipoEncontrado != null) {
                    int idEquipo = equipoEncontrado.getId();
                    boolean equipoEliminad = equipoDAO.eliminarEquipo(idEquipo);
                    if (equipoEliminad) {
                        System.out.println("Equipo eliminado correctamente.");
                    } else {
                        System.out.println("No existe el equipo: " + nombreEquipo);
                    }
                }
            }
            case 8 -> {
                // 8. Mostrar pilotos de un equipo
                System.out.println("Introduzca el nombre del equipo para mostrar sus pilotos:");
                String nombreEquipo = sc.nextLine();
                Equipo equipoEncontrado = equipoDAO.buscarEquipoPorNombre(nombreEquipo.toLowerCase());
                if (equipoEncontrado != null) {
                    System.out.println(pilotoDAO.mostrarPilotosPorEquipo(equipoEncontrado.getId()));
                }
            }
            case 9 -> System.out.println(pilotoDAO.mostrarPilotos());

            case 10 -> System.out.println("Saliendo...");
            default -> System.out.println("Opción no válida. Inténtalo de nuevo.");
        }
    }
}