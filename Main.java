import java.sql.*;
import java.util.Scanner;

public class Main {

    // --- CONFIGURACIÓN DE CONEXIÓN ---
    private static final String URL = "jdbc:mysql://localhost:3306/BDNotas?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "Electrodomestico24";

    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int opcion = 0;
        do {
            System.out.println("\n========================================");
            System.out.println("   UNIVERSIDAD MARIANO GÁLVEZ - NOTAS");
            System.out.println("========================================");
            System.out.println("1. Ingreso de Alumnos");
            System.out.println("2. Ingreso de Notas");
            System.out.println("3. Eliminar Alumnos");
            System.out.println("4. Actualizar datos de Alumnos");
            System.out.println("5. Buscar Alumno (Carnet o Nombre)");
            System.out.println("6. Obtener Promedios por Sección");
            System.out.println("7. Listar todos los Alumnos");
            System.out.println("8. Salir");
            System.out.print("Seleccione una opción: ");

            try {
                opcion = Integer.parseInt(sc.nextLine());
                switch (opcion) {
                    case 1 -> ingresarAlumno();
                    case 2 -> ingresarNotas();
                    case 3 -> eliminarAlumno();
                    case 4 -> actualizarAlumno();
                    case 5 -> buscarAlumno();
                    case 6 -> obtenerPromedios();
                    case 7 -> listarAlumnos();
                    case 8 -> System.out.println("Cerrando sistema...");
                    default -> System.out.println("Opción no válida.");
                }
            } catch (Exception e) {
                System.out.println("Error: Ingrese un número válido.");
                opcion = 0;
            }
        } while (opcion != 8);
    }
    private static void actualizarAlumno() {
        System.out.print("Ingrese el carnet del alumno a actualizar: ");
        String carnet = sc.nextLine();

        // Primero verificamos si existe (Condición 4)
        String sqlBusqueda = "SELECT * FROM alumnos WHERE carnet = ?";
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement psBusq = con.prepareStatement(sqlBusqueda)) {

            psBusq.setString(1, carnet);
            ResultSet rs = psBusq.executeQuery();

            if (rs.next()) {
                System.out.println("Alumno encontrado: " + rs.getString("nombres") + " " + rs.getString("apellidos"));
                System.out.print("Nuevo Nombre: "); String nom = sc.nextLine();
                System.out.print("Nuevo Apellido: "); String ape = sc.nextLine();
                System.out.print("Nueva Nota Zona: "); double zona = Double.parseDouble(sc.nextLine());
                System.out.print("Nueva Nota Final: "); double nfinal = Double.parseDouble(sc.nextLine());
                double prom = zona + nfinal;

                String sqlUpd = "UPDATE alumnos SET nombres=?, apellidos=?, nota_zona=?, nota_final=?, promedio=? WHERE carnet=?";
                PreparedStatement psUpd = con.prepareStatement(sqlUpd);
                psUpd.setString(1, nom);
                psUpd.setString(2, ape);
                psUpd.setDouble(3, zona);
                psUpd.setDouble(4, nfinal);
                psUpd.setDouble(5, prom);
                psUpd.setString(6, carnet);
                psUpd.executeUpdate();
                System.out.println("✅ Datos y notas actualizados correctamente.");
            } else {
                System.out.println("❌ El alumno con carnet " + carnet + " no existe.");
            }
        } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
    }

    // 5. Buscar alumnos por Carnet o por Nombre
    private static void buscarAlumno() {
        System.out.print("Ingrese el nombre o carnet a buscar: ");
        String busqueda = sc.nextLine();
        String sql = "SELECT * FROM alumnos WHERE carnet = ? OR nombres LIKE ?";

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, busqueda);
            ps.setString(2, "%" + busqueda + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                System.out.println("\n[RESULTADO]");
                System.out.println("Carnet: " + rs.getString("carnet") + " | Alumno: " + rs.getString("nombres") + " " + rs.getString("apellidos"));
                System.out.println("Sección: " + rs.getString("seccion") + " | Promedio Actual: " + rs.getDouble("promedio"));
            }
        } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
    }

    // 6. Obtener Promedios (Por sección)
    private static void obtenerPromedios() {
        String sql = "SELECT seccion, AVG(promedio) as media FROM alumnos GROUP BY seccion";
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n--- PROMEDIO GENERAL POR SECCIÓN ---");
            while (rs.next()) {
                System.out.println("Sección " + rs.getString("seccion") + ": " + rs.getDouble("media") + " pts.");
            }
        } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
    }
    // --- MÉTODOS DE OPERACIÓN ---

    private static void ingresarAlumno() {
        System.out.print("Carnet: "); String carnet = sc.nextLine();
        System.out.print("Nombres: "); String nom = sc.nextLine();
        System.out.print("Apellidos: "); String ape = sc.nextLine();
        System.out.print("Sección (A/B): "); String sec = sc.nextLine().toUpperCase();

        String sql = "INSERT INTO alumnos (carnet, nombres, apellidos, seccion) VALUES (?,?,?,?)";
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, carnet);
            ps.setString(2, nom);
            ps.setString(3, ape);
            ps.setString(4, sec);
            ps.executeUpdate();
            System.out.println("✅ Alumno registrado correctamente.");
        } catch (SQLException e) { System.out.println("❌ Error al insertar: " + e.getMessage()); }
    }

    private static void ingresarNotas() {
        System.out.print("Ingrese carnet del alumno: "); String carnet = sc.nextLine();
        System.out.print("Nota de Zona: "); double zona = Double.parseDouble(sc.nextLine());
        System.out.print("Nota Final: "); double notaF = Double.parseDouble(sc.nextLine());

        // --- ESTA ES LA LÓGICA DE NEGOCIO QUE DEBES EXPLICAR ---
        if (zona < 0 || zona > 70 || notaF < 0 || notaF > 30) {
            System.out.println("❌ Error: Zona máx 70, Final máx 30. No se guardó.");
            return; // Detiene el proceso
        }

        double promedio = zona + notaF;

    }
    private static void eliminarAlumno() {
        System.out.print("Ingrese Carnet o Nombre a eliminar: ");
        String dato = sc.nextLine();

        System.out.print("¿Seguro que desea eliminarlo? (S/N): ");
        if (sc.nextLine().equalsIgnoreCase("S")) {
            String sql = "DELETE FROM alumnos WHERE carnet = ? OR nombres LIKE ?";
            try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, dato);
                ps.setString(2, "%" + dato + "%");
                int f = ps.executeUpdate();
                System.out.println(f > 0 ? "✅ Eliminado." : "❌ No encontrado.");
            } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
        }
    }

    private static void listarAlumnos() {
        System.out.print("¿De qué sección desea listar alumnos? (A/B): ");
        String sec = sc.nextLine().toUpperCase();

        System.out.println("¿Cómo desea ordenar la lista?");
        System.out.println("1. Por Carnet | 2. Por Nombre | 3. Por Apellido | 4. Por Nota");
        String ordenOpc = sc.nextLine();
        String campoOrden = switch (ordenOpc) {
            case "2" -> "nombres";
            case "3" -> "apellidos";
            case "4" -> "promedio DESC"; // Los mejores primero
            default -> "carnet";
        };

        String sql = "SELECT * FROM alumnos WHERE seccion = ? ORDER BY " + campoOrden;

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sec);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n--- LISTADO SECCIÓN " + sec + " ---");
            System.out.printf("%-12s %-15s %-15s %-10s\n", "CARNET", "NOMBRES", "APELLIDOS", "PROMEDIO");
            while (rs.next()) {
                System.out.printf("%-12s %-15s %-15s %-10.2f\n",
                        rs.getString("carnet"), rs.getString("nombres"),
                        rs.getString("apellidos"), rs.getDouble("promedio"));
            }
        } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
    }

    // Los métodos de Buscar, Promedios y Actualizar siguen la misma lógica...xd
}