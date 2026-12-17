package modelo.seguridad;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.awt.Component;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public final class HardwareLock {

    private static final String SALT_EQUIPO = "AK_HW_2026_ARTKITCHEN_CR";
    private static final Path DEVICES_FILE = Path.of("data", "devices.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST_TYPE = new TypeToken<List<EquipoAutorizado>>() {}.getType();

    public static class EquipoAutorizado {
        public String idEquipo;
        public String nombrePc;
        public String fechaRegistro;
    }

    private HardwareLock() {}

    public static boolean verificarEquipo(Component parent) {
        try {
            Files.createDirectories(DEVICES_FILE.getParent());
            String idActual = obtenerIdEquipo();
            List<EquipoAutorizado> lista = cargarEquipos();

            // Si es la primera vez que se instala el sistema en la empresa, autoriza esta PC inicial
            if (lista.isEmpty()) {
                registrarEquipo(lista, idActual);
                return true;
            }

            for (EquipoAutorizado eq : lista) {
                if (idActual.equals(eq.idEquipo)) {
                    return true;
                }
            }

            // Equipo desconocido: permitir autorizarlo solo con credenciales de ADMIN
            Object[] opciones = {"Autorizar este equipo (Admin)", "Salir"};
            int op = JOptionPane.showOptionDialog(
                    parent,
                    "Este equipo no está autorizado para ejecutar ArtKitchen.\n\n" +
                    "Código de equipo: " + idActual + "\n" +
                    "Si es una computadora nueva del taller, el administrador puede autorizarla ahora.",
                    "Equipo no autorizado",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.WARNING_MESSAGE,
                    null,
                    opciones,
                    opciones[0]
            );

            if (op == 0 && AuthService.autenticarSoloAdmin(parent)) {
                registrarEquipo(lista, idActual);
                AuthService.registrarAuditoria("EQUIPO_AUTORIZADO id=" + idActual);
                JOptionPane.showMessageDialog(parent, "Equipo autorizado correctamente.", "OK", JOptionPane.INFORMATION_MESSAGE);
                return true;
            }
            return false;

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Error verificando equipo:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private static void registrarEquipo(List<EquipoAutorizado> lista, String idEquipo) throws Exception {
        EquipoAutorizado nuevo = new EquipoAutorizado();
        nuevo.idEquipo = idEquipo;
        nuevo.nombrePc = System.getenv("COMPUTERNAME") != null ? System.getenv("COMPUTERNAME") : "PC";
        nuevo.fechaRegistro = LocalDateTime.now().toString();
        lista.add(nuevo);

        Path tmp = DEVICES_FILE.resolveSibling("devices.json.tmp");
        Files.writeString(tmp, GSON.toJson(lista), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        Files.move(tmp, DEVICES_FILE, StandardCopyOption.REPLACE_EXISTING);
    }

    private static List<EquipoAutorizado> cargarEquipos() throws Exception {
        if (!Files.exists(DEVICES_FILE)) return new ArrayList<>();
        String json = Files.readString(DEVICES_FILE, StandardCharsets.UTF_8);
        List<EquipoAutorizado> l = GSON.fromJson(json, LIST_TYPE);
        return (l != null) ? l : new ArrayList<>();
    }

    public static String obtenerIdEquipo() {
        String guid = ejecutarComando("reg", "query", "HKLM\\SOFTWARE\\Microsoft\\Cryptography", "/v", "MachineGuid");
        String uuid = ejecutarComando("powershell", "-NoProfile", "-Command",
                "(Get-CimInstance Win32_ComputerSystemProduct).UUID");
        String base = SALT_EQUIPO + "|" + guid + "|" + uuid;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(base.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < 6; i++) {
                hex.append(String.format("%02X", hash[i]));
            }
            String s = hex.toString();
            return "AK-" + s.substring(0, 4) + "-" + s.substring(4, 8) + "-" + s.substring(8, 12);
        } catch (Exception e) {
            throw new RuntimeException("No se pudo generar huella de equipo", e);
        }
    }

    private static String ejecutarComando(String... cmd) {
        try {
            Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
            StringBuilder out = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    out.append(line.trim()).append(" ");
                }
            }
            p.waitFor();
            return out.toString().trim();
        } catch (Exception e) {
            return "ERR";
        }
    }
    public static List<EquipoAutorizado> listarEquipos() {
        try {
            return cargarEquipos();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static void autorizarPorCodigo(String codigo, String nombrePc) throws Exception {
        String id = (codigo == null) ? "" : codigo.trim().toUpperCase();
        if (!id.matches("AK-[0-9A-F]{4}-[0-9A-F]{4}-[0-9A-F]{4}")) {
            throw new IllegalArgumentException("Formato inválido. Debe ser AK-XXXX-XXXX-XXXX.");
        }
        Files.createDirectories(DEVICES_FILE.getParent());
        List<EquipoAutorizado> lista = cargarEquipos();
        for (EquipoAutorizado eq : lista) {
            if (id.equalsIgnoreCase(eq.idEquipo)) {
                throw new IllegalArgumentException("Ese equipo ya está autorizado.");
            }
        }
        EquipoAutorizado nuevo = new EquipoAutorizado();
        nuevo.idEquipo = id;
        nuevo.nombrePc = (nombrePc == null || nombrePc.isBlank()) ? "PC Taller" : nombrePc.trim();
        nuevo.fechaRegistro = LocalDateTime.now().toString();
        lista.add(nuevo);
        guardarLista(lista);
    }

    public static void eliminarEquipo(String idEquipo) throws Exception {
        List<EquipoAutorizado> lista = cargarEquipos();
        lista.removeIf(eq -> eq.idEquipo != null && eq.idEquipo.equalsIgnoreCase(idEquipo));
        guardarLista(lista);
    }

    private static void guardarLista(List<EquipoAutorizado> lista) throws Exception {
        Path tmp = DEVICES_FILE.resolveSibling("devices.json.tmp");
        Files.writeString(tmp, GSON.toJson(lista), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        Files.move(tmp, DEVICES_FILE, StandardCopyOption.REPLACE_EXISTING);
    }
}