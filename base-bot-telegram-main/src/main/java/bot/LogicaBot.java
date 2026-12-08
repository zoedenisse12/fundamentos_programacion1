package bot;

import java.util.Locale;

public class LogicaBot {

    private final String[] alumnos = new String[20];
    private final String[][] materias = new String[20][];
    private final int[][] calificaciones = new int[20][];

    private int cantidadAlumnos = 0;

    private int paso = 0;
    private boolean activo = false;

    private String nombreTemporal;
    private int cantidadMaterias;
    private int materiaActual;
    private String[] materiasTemporales;
    private int[] calificacionesTemporales;
    private String nombreBusqueda;

    public String responder(String mensaje) {
        if (mensaje == null) {
            return "No recibí ningún mensaje. Escribe hola para comenzar.";
        }

        mensaje = mensaje.trim();

        if (mensaje.equalsIgnoreCase("cancelar")) {
            if (activo) {
                limpiarRegistro();
                paso = 0;
                return mostrarMenu("Operación cancelada.");
            }
            return "Escribe hola para iniciar el bot.";
        }

        if (mensaje.equalsIgnoreCase("hola") || mensaje.equalsIgnoreCase("menu")) {
            activo = true;
            limpiarRegistro();
            paso = 0;
            return mostrarMenu("¡Hola! Bienvenido al registro de calificaciones.");
        }

        if (!activo) {
            return "El bot está inactivo. Escribe hola para comenzar.";
        }

        switch (paso) {
            case 0:
                return procesarOpcion(mensaje);

            case 1:
                nombreTemporal = mensaje;
                if (nombreTemporal.isEmpty()) {
                    return "Escribe un nombre válido para el alumno.";
                }
                paso = 2;
                return "¿Cuántas materias tiene " + nombreTemporal + "?";

            case 2:
                return recibirCantidadMaterias(mensaje);

            case 3:
                materiasTemporales[materiaActual] = mensaje;
                if (mensaje.isEmpty()) {
                    return "Escribe un nombre válido para la materia.";
                }
                paso = 4;
                return "Escribe la calificación de " + materiasTemporales[materiaActual]
                        + " (de 0 a 100).";

            case 4:
                return recibirCalificacion(mensaje);

            case 5:
                return buscarAlumno(mensaje);

            default:
                paso = 0;
                return mostrarMenu("Ocurrió un problema con el proceso. Regresamos al menú.");
        }
    }

    private String procesarOpcion(String mensaje) {
        switch (mensaje) {
            case "1":
                if (cantidadAlumnos >= alumnos.length) {
                    return mostrarMenu("Ya se alcanzó el límite de 20 alumnos.");
                }
                limpiarRegistro();
                paso = 1;
                return "REGISTRAR ALUMNO\nEscribe el nombre del alumno.";

            case "2":
                return mostrarGrupo();

            case "3":
                if (cantidadAlumnos == 0) {
                    return mostrarMenu("Todavía no hay alumnos registrados.");
                }
                paso = 5;
                return "BUSCAR ALUMNO\nEscribe el nombre que deseas buscar.";

            case "4":
                return promedioGeneralYMejor();

            case "5":
                activo = false;
                paso = 0;
                limpiarRegistro();
                return "Has salido del menú. ¡Hasta luego!\nEscribe hola cuando quieras volver a utilizar el bot.";

            default:
                return mostrarMenu("Opción no válida. Elige un número del 1 al 5.");
        }
    }

    private String recibirCantidadMaterias(String mensaje) {
        int numero;

        try {
            numero = Integer.parseInt(mensaje);
        } catch (NumberFormatException e) {
            return "La cantidad debe ser un número entero. ¿Cuántas materias tiene "
                    + nombreTemporal + "?";
        }

        if (numero <= 0) {
            return "La cantidad de materias debe ser mayor que cero. Inténtalo nuevamente.";
        }

        cantidadMaterias = numero;
        materiaActual = 0;
        materiasTemporales = new String[cantidadMaterias];
        calificacionesTemporales = new int[cantidadMaterias];

        paso = 3;
        return "Escribe el nombre de la materia 1 de " + cantidadMaterias + ".";
    }

    private String recibirCalificacion(String mensaje) {
        int calificacion;

        try {
            calificacion = Integer.parseInt(mensaje);
        } catch (NumberFormatException e) {
            return "La calificación debe ser un número entero de 0 a 100. "
                    + "Vuelve a escribir la calificación de "
                    + materiasTemporales[materiaActual] + ".";
        }

        if (calificacion < 0 || calificacion > 100) {
            return "Calificación no válida. Debe estar entre 0 y 100. "
                    + "Vuelve a escribir la calificación de "
                    + materiasTemporales[materiaActual] + ".";
        }

        calificacionesTemporales[materiaActual] = calificacion;
        materiaActual++;

        if (materiaActual < cantidadMaterias) {
            paso = 3;
            return "Escribe el nombre de la materia " + (materiaActual + 1)
                    + " de " + cantidadMaterias + ".";
        }

        alumnos[cantidadAlumnos] = nombreTemporal;
        materias[cantidadAlumnos] = materiasTemporales;
        calificaciones[cantidadAlumnos] = calificacionesTemporales;
        cantidadAlumnos++;

        String respuesta = "Alumno registrado correctamente.\n"
                + "Nombre: " + nombreTemporal + "\n"
                + "Materias registradas: " + cantidadMaterias + "\n"
                + "Promedio: " + formato(promedioDe(cantidadAlumnos - 1));

        limpiarRegistro();
        paso = 0;
        return mostrarMenu(respuesta);
    }

    private String mostrarGrupo() {
        if (cantidadAlumnos == 0) {
            return mostrarMenu("Todavía no hay alumnos registrados.");
        }

        StringBuilder respuesta = new StringBuilder("GRUPO REGISTRADO\n");

        for (int i = 0; i < cantidadAlumnos; i++) {
            respuesta.append("\nAlumno: ").append(alumnos[i]).append("\n");

            for (int j = 0; j < materias[i].length; j++) {
                respuesta.append("- ").append(materias[i][j])
                        .append(": ").append(calificaciones[i][j]).append("\n");
            }

            respuesta.append("Promedio: ")
                    .append(formato(promedioDe(i))).append("\n");
        }

        return mostrarMenu(respuesta.toString());
    }

    private String buscarAlumno(String nombre) {
        nombreBusqueda = nombre.trim();

        for (int i = 0; i < cantidadAlumnos; i++) {
            if (alumnos[i].equalsIgnoreCase(nombreBusqueda)) {
                StringBuilder respuesta = new StringBuilder();
                respuesta.append("ALUMNO ENCONTRADO\n")
                        .append("Nombre: ").append(alumnos[i]).append("\n");

                for (int j = 0; j < materias[i].length; j++) {
                    respuesta.append("- ").append(materias[i][j])
                            .append(": ").append(calificaciones[i][j]).append("\n");
                }

                respuesta.append("Promedio: ").append(formato(promedioDe(i)));
                paso = 0;
                return mostrarMenu(respuesta.toString());
            }
        }

        paso = 0;
        return mostrarMenu("El alumno \"" + nombreBusqueda + "\" no está registrado.");
    }

    private String promedioGeneralYMejor() {
        if (cantidadAlumnos == 0) {
            return mostrarMenu("Todavía no hay alumnos registrados.");
        }

        double sumaPromedios = 0;
        int mejorIndice = 0;
        double mejorPromedio = promedioDe(0);

        for (int i = 0; i < cantidadAlumnos; i++) {
            double promedio = promedioDe(i);
            sumaPromedios += promedio;

            if (promedio > mejorPromedio) {
                mejorPromedio = promedio;
                mejorIndice = i;
            }
        }

        double promedioGeneral = sumaPromedios / cantidadAlumnos;

        String respuesta = "PROMEDIO GENERAL DEL GRUPO\n"
                + "Promedio general: " + formato(promedioGeneral) + "\n\n"
                + "MEJOR ALUMNO\n"
                + "Nombre: " + alumnos[mejorIndice] + "\n"
                + "Promedio: " + formato(mejorPromedio);

        return mostrarMenu(respuesta);
    }

    private double promedioDe(int indice) {
        int suma = 0;

        for (int j = 0; j < calificaciones[indice].length; j++) {
            suma += calificaciones[indice][j];
        }

        return (double) suma / calificaciones[indice].length;
    }

    private String formato(double numero) {
        return String.format(Locale.US, "%.1f", numero);
    }

    private String mostrarMenu(String mensaje) {
        return mensaje + "\n\nMENÚ\n"
                + "1. Registrar alumno\n"
                + "2. Mostrar grupo\n"
                + "3. Buscar alumno\n"
                + "4. Promedio general y mejor alumno\n"
                + "5. Salir\n\n"
                + "Escribe el número de la opción que deseas.";
    }

    private void limpiarRegistro() {
        nombreTemporal = null;
        cantidadMaterias = 0;
        materiaActual = 0;
        materiasTemporales = null;
        calificacionesTemporales = null;
        nombreBusqueda = null;
    }
}
