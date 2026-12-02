package modelo.seguridad;

import java.awt.Component;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Arrays;
import javax.swing.*;

public final class AuthService {

    private static final Path AUTH_FILE = Path.of("data", "admin.auth");

    private AuthService() {}

    public static boolean requireAdmin(Component parent) {
        try {
            Files.createDirectories(AUTH_FILE.getParent());

            if (!Files.exists(AUTH_FILE)) {
                // Primera vez: crear contraseña (no hay nada hardcodeado)
                return setupFirstPassword(parent);
            }

            // Pedir contraseña y validar
            return promptAndValidate(parent);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent,
                    "Error de seguridad:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private static boolean setupFirstPassword(Component parent) throws IOException {
        JOptionPane.showMessageDialog(parent,
                "No hay contraseña configurada.\nCree una contraseña para acceder a la base de datos.",
                "Configurar contraseña", JOptionPane.INFORMATION_MESSAGE);

        char[] p1 = askPassword(parent, "Nueva contraseña:");
        if (p1 == null) return false;

        char[] p2 = askPassword(parent, "Repita la contraseña:");
        if (p2 == null) { Arrays.fill(p1, '\0'); return false; }

        if (!Arrays.equals(p1, p2)) {
            Arrays.fill(p1, '\0'); Arrays.fill(p2, '\0');
            JOptionPane.showMessageDialog(parent,
                    "Las contraseñas no coinciden.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (p1.length < 6) {
            Arrays.fill(p1, '\0'); Arrays.fill(p2, '\0');
            JOptionPane.showMessageDialog(parent,
                    "Use al menos 6 caracteres.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        byte[] salt = PasswordUtil.newSalt();
        byte[] hash = PasswordUtil.pbkdf2(p1, salt);

        // Guardar SOLO salt+hash (Base64). No se guarda la contraseña.
        String content = "salt=" + PasswordUtil.b64(salt) + "\n" +
                         "hash=" + PasswordUtil.b64(hash) + "\n";
        Files.writeString(AUTH_FILE, content, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);

        Arrays.fill(p1, '\0'); Arrays.fill(p2, '\0');

        JOptionPane.showMessageDialog(parent,
                "Contraseña creada. Ya puede entrar.",
                "OK", JOptionPane.INFORMATION_MESSAGE);

        return true;
    }

    private static boolean promptAndValidate(Component parent) throws IOException {
        String file = Files.readString(AUTH_FILE, StandardCharsets.UTF_8);

        String saltB64 = readValue(file, "salt");
        String hashB64 = readValue(file, "hash");

        byte[] salt = PasswordUtil.fromB64(saltB64);
        byte[] storedHash = PasswordUtil.fromB64(hashB64);

        // 3 intentos
        for (int attempt = 1; attempt <= 3; attempt++) {
            char[] pass = askPassword(parent, "Contraseña (intento " + attempt + " de 3):");
            if (pass == null) return false;

            byte[] calcHash = PasswordUtil.pbkdf2(pass, salt);
            Arrays.fill(pass, '\0');

            if (PasswordUtil.constantTimeEquals(storedHash, calcHash)) {
                return true;
            } else {
                JOptionPane.showMessageDialog(parent,
                        "Contraseña incorrecta.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        return false;
    }

    private static String readValue(String file, String key) {
        for (String line : file.split("\\R")) {
            line = line.trim();
            if (line.startsWith(key + "=")) {
                return line.substring((key + "=").length()).trim();
            }
        }
        throw new IllegalStateException("Archivo auth inválido: falta " + key);
    }

    private static char[] askPassword(Component parent, String label) {
        JPasswordField pf = new JPasswordField();
        Object[] msg = { label, pf };

        int ok = JOptionPane.showConfirmDialog(
                parent, msg, "Autenticación",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (ok != JOptionPane.OK_OPTION) return null;
        return pf.getPassword();
    }
}
