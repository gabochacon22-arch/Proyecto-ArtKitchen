package modelo.seguridad;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.awt.Component;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.*;
import vista.seguridad.Dlg_Login;

public final class AuthService {

    public enum Rol { ADMIN, OPERADOR }

    public static class Usuario {
        public String username;
        public Rol rol;
        public String saltB64;
        public String hashB64;
        public int intentosFallidos;
        public long bloqueadoHastaMs;
    }

    private static class AuthStore {
        public List<Usuario> usuarios = new ArrayList<>();
        public String recoverySaltB64;
        public String recoveryHashB64;
    }

    private static final Path USERS_FILE = Path.of("data", "users.json");
    private static final Path AUDIT_FILE = Path.of("data", "audit.log");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final SecureRandom RNG = new SecureRandom();
    private static final int MAX_INTENTOS = 5;
    private static final long BLOQUEO_MS = 5 * 60 * 1000L;

    private static Usuario sesionActual = null;

    private AuthService() {}

    public static Usuario getSesionActual() { return sesionActual; }
    public static boolean esAdmin() { return sesionActual != null && sesionActual.rol == Rol.ADMIN; }

    /** Llamar al iniciar la aplicación antes de abrir frm_principal. */
    public static boolean iniciarSesion(Component parent) {
        try {
            Files.createDirectories(USERS_FILE.getParent());
            if (!Files.exists(USERS_FILE) || cargarStore().usuarios.isEmpty()) {
                return configuracionInicial(parent);
            }
            return mostrarDialogoLogin(parent);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Error de seguridad:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /** Llamar antes de abrir módulos sensibles (Base de Datos, Editor de Precios, etc.). */
    public static boolean requireAdmin(Component parent) {
        if (esAdmin()) return true;
        JOptionPane.showMessageDialog(parent,
                "Acceso denegado. Esta función requiere permisos de Administrador.",
                "Permiso insuficiente", JOptionPane.WARNING_MESSAGE);
        registrarAuditoria("ACCESO_DENEGADO_ADMIN usuario=" + (sesionActual != null ? sesionActual.username : "ninguno"));
        return false;
    }

    /** Usado por HardwareLock cuando se instala el programa en una PC nueva. */
    public static boolean autenticarSoloAdmin(Component parent) {
        try {
            if (!Files.exists(USERS_FILE)) return true;
            AuthStore store = cargarStore();
            JTextField txtUser = new JTextField();
            JPasswordField pf = new JPasswordField();
            JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
            p.add(new JLabel("Usuario Admin:")); p.add(txtUser);
            p.add(new JLabel("Contraseña Admin:")); p.add(pf);

            if (JOptionPane.showConfirmDialog(parent, p, "Autorización de Administrador",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
                return false;
            }
            char[] pass = pf.getPassword();
            try {
                Usuario u = buscarUsuario(store, txtUser.getText().trim().toLowerCase());
                if (u == null || u.rol != Rol.ADMIN) return false;
                byte[] calc = PasswordUtil.pbkdf2(pass, PasswordUtil.fromB64(u.saltB64));
                return PasswordUtil.constantTimeEquals(PasswordUtil.fromB64(u.hashB64), calc);
            } finally {
                Arrays.fill(pass, '\0');
            }
        } catch (Exception e) {
            return false;
        }
    }

    public static List<Usuario> listarUsuarios() {
        try {
            return cargarStore().usuarios;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    /** Permite al administrador crear cuentas de operadores desde la gestión de usuarios. */
    public static void crearOperador(Component parent) {
        if (!requireAdmin(parent)) return;
        try {
            AuthStore store = cargarStore();
            JTextField txtUser = new JTextField();
            JPasswordField pf1 = new JPasswordField();
            JPasswordField pf2 = new JPasswordField();

            JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
            panel.add(new JLabel("Usuario operador:")); panel.add(txtUser);
            panel.add(new JLabel("Contraseña (mín. 8):")); panel.add(pf1);
            panel.add(new JLabel("Repetir contraseña:")); panel.add(pf2);

            if (JOptionPane.showConfirmDialog(parent, panel, "Nuevo operador",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
                return;
            }

            String user = txtUser.getText().trim().toLowerCase();
            char[] p1 = pf1.getPassword();
            char[] p2 = pf2.getPassword();
            try {
                if (user.length() < 3 || buscarUsuario(store, user) != null) {
                    JOptionPane.showMessageDialog(parent, "Usuario inválido o ya existente.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (!validarPasswordNueva(parent, p1, p2)) return;

                Usuario u = crearRegistroUsuario(user, Rol.OPERADOR, p1);
                store.usuarios.add(u);
                guardarStoreAtomico(store);
                registrarAuditoria("OPERADOR_CREADO por=" + sesionActual.username + " nuevo=" + user);
                JOptionPane.showMessageDialog(parent, "Operador '" + user + "' creado.", "OK", JOptionPane.INFORMATION_MESSAGE);
            } finally {
                Arrays.fill(p1, '\0');
                Arrays.fill(p2, '\0');
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Error creando usuario:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void cambiarPasswordUsuario(Component parent, String username) {
        if (!requireAdmin(parent)) return;
        try {
            AuthStore store = cargarStore();
            Usuario u = buscarUsuario(store, username);
            if (u == null) return;

            JPasswordField pf1 = new JPasswordField();
            JPasswordField pf2 = new JPasswordField();
            JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
            p.add(new JLabel("Nueva contraseña (mín. 8):")); p.add(pf1);
            p.add(new JLabel("Repetir contraseña:")); p.add(pf2);

            if (JOptionPane.showConfirmDialog(parent, p, "Cambiar clave de " + username,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
                return;
            }

            char[] p1 = pf1.getPassword(), p2 = pf2.getPassword();
            try {
                if (!validarPasswordNueva(parent, p1, p2)) return;
                byte[] salt = PasswordUtil.newSalt();
                u.saltB64 = PasswordUtil.b64(salt);
                u.hashB64 = PasswordUtil.b64(PasswordUtil.pbkdf2(p1, salt));
                u.intentosFallidos = 0;
                u.bloqueadoHastaMs = 0;
                guardarStoreAtomico(store);
                registrarAuditoria("CLAVE_CAMBIADA por=" + sesionActual.username + " objetivo=" + username);
                JOptionPane.showMessageDialog(parent, "Contraseña actualizada.", "OK", JOptionPane.INFORMATION_MESSAGE);
            } finally {
                Arrays.fill(p1, '\0');
                Arrays.fill(p2, '\0');
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void desbloquearUsuario(Component parent, String username) {
        if (!requireAdmin(parent)) return;
        try {
            AuthStore store = cargarStore();
            Usuario u = buscarUsuario(store, username);
            if (u == null) return;
            u.intentosFallidos = 0;
            u.bloqueadoHastaMs = 0;
            guardarStoreAtomico(store);
            registrarAuditoria("USUARIO_DESBLOQUEADO por=" + sesionActual.username + " objetivo=" + username);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void eliminarUsuario(Component parent, String username) {
        if (!requireAdmin(parent)) return;
        try {
            AuthStore store = cargarStore();
            Usuario u = buscarUsuario(store, username);
            if (u == null) return;
            if (u.rol == Rol.ADMIN) {
                JOptionPane.showMessageDialog(parent, "No se puede eliminar la cuenta de Administrador.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (JOptionPane.showConfirmDialog(parent, "¿Eliminar al usuario '" + username + "'?",
                    "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }

            store.usuarios.remove(u);
            guardarStoreAtomico(store);
            registrarAuditoria("USUARIO_ELIMINADO por=" + sesionActual.username + " objetivo=" + username);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static boolean configuracionInicial(Component parent) throws IOException {
        JTextField txtUser = new JTextField("admin");
        JPasswordField pf1 = new JPasswordField();
        JPasswordField pf2 = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        panel.add(new JLabel("Usuario administrador:")); panel.add(txtUser);
        panel.add(new JLabel("Contraseña (mín. 8):")); panel.add(pf1);
        panel.add(new JLabel("Repetir contraseña:")); panel.add(pf2);

        if (JOptionPane.showConfirmDialog(parent, panel, "Configuración inicial de seguridad",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return false;
        }

        String user = txtUser.getText().trim().toLowerCase();
        char[] p1 = pf1.getPassword();
        char[] p2 = pf2.getPassword();
        try {
            if (user.length() < 3) {
                JOptionPane.showMessageDialog(parent, "El usuario debe tener al menos 3 caracteres.", "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if (!validarPasswordNueva(parent, p1, p2)) return false;

            AuthStore store = new AuthStore();
            Usuario admin = crearRegistroUsuario(user, Rol.ADMIN, p1);
            store.usuarios.add(admin);

            String claveMaestra = asignarNuevaClaveMaestra(store);
            guardarStoreAtomico(store);

            mostrarClaveMaestraUnica(parent, claveMaestra);
            sesionActual = admin;
            registrarAuditoria("CONFIGURACION_INICIAL admin=" + user);
            return true;
        } finally {
            Arrays.fill(p1, '\0');
            Arrays.fill(p2, '\0');
        }
    }

    private static boolean mostrarDialogoLogin(Component parent) throws IOException {
        while (true) {
            AuthStore store = cargarStore();

            Dlg_Login dlg = new Dlg_Login(null);
            dlg.setVisible(true);

            if (dlg.getAccion() == Dlg_Login.Accion.OLVIDE_CLAVE) {
                flujoRecuperacion(parent, store);
                continue;
            }
            if (dlg.getAccion() != Dlg_Login.Accion.INGRESAR) {
                return false;
            }

            String user = dlg.getUsuario();
            char[] pass = dlg.getPassword();
            try {
                Usuario u = buscarUsuario(store, user);
                if (u == null) {
                    registrarAuditoria("LOGIN_FALLIDO usuario_inexistente=" + user);
                    JOptionPane.showMessageDialog(parent, "Usuario o contraseña incorrectos.", "Error", JOptionPane.ERROR_MESSAGE);
                    continue;
                }

                long ahora = System.currentTimeMillis();
                if (u.bloqueadoHastaMs > ahora) {
                    long segs = (u.bloqueadoHastaMs - ahora) / 1000 + 1;
                    JOptionPane.showMessageDialog(parent,
                            "Cuenta bloqueada temporalmente. Intente en " + segs + " segundos.",
                            "Bloqueado", JOptionPane.WARNING_MESSAGE);
                    continue;
                }

                byte[] salt = PasswordUtil.fromB64(u.saltB64);
                byte[] storedHash = PasswordUtil.fromB64(u.hashB64);
                byte[] calcHash = PasswordUtil.pbkdf2(pass, salt);

                if (PasswordUtil.constantTimeEquals(storedHash, calcHash)) {
                    u.intentosFallidos = 0;
                    u.bloqueadoHastaMs = 0;
                    guardarStoreAtomico(store);
                    sesionActual = u;
                    registrarAuditoria("LOGIN_OK usuario=" + u.username + " rol=" + u.rol);
                    return true;
                } else {
                    u.intentosFallidos++;
                    if (u.intentosFallidos >= MAX_INTENTOS) {
                        u.bloqueadoHastaMs = ahora + BLOQUEO_MS;
                        u.intentosFallidos = 0;
                        registrarAuditoria("CUENTA_BLOQUEADA usuario=" + u.username);
                    } else {
                        registrarAuditoria("LOGIN_FALLIDO usuario=" + u.username + " intentos=" + u.intentosFallidos);
                    }
                    guardarStoreAtomico(store);
                    JOptionPane.showMessageDialog(parent, "Usuario o contraseña incorrectos.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } finally {
                Arrays.fill(pass, '\0');
            }
        }
    }

    private static void flujoRecuperacion(Component parent, AuthStore store) throws IOException {
        Object[] metodos = {"Enviar código al correo (Internet)", "Usar clave maestra (Sin internet)", "Cancelar"};
        int sel = JOptionPane.showOptionDialog(parent,
                "Seleccione el método de recuperación de administrador:",
                "Recuperar acceso", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, metodos, metodos[0]);

        boolean verificado = false;
        boolean rotarClaveMaestra = false;

        if (sel == 0) {
            RecoveryEndpointClient.Resultado rEnvio = RecoveryEndpointClient.solicitarCodigo();
            if (!rEnvio.ok()) {
                JOptionPane.showMessageDialog(parent, rEnvio.mensaje(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String codigo = JOptionPane.showInputDialog(parent,
                    rEnvio.mensaje() + "\nIngrese el código de 6 dígitos:");
            if (codigo == null || codigo.isBlank()) return;

            RecoveryEndpointClient.Resultado rVerif = RecoveryEndpointClient.verificarCodigo(codigo);
            if (!rVerif.ok()) {
                registrarAuditoria("RECUPERACION_EMAIL_FALLIDA");
                JOptionPane.showMessageDialog(parent, rVerif.mensaje(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            verificado = true;
            registrarAuditoria("RECUPERACION_EMAIL_OK");

        } else if (sel == 1) {
            JPasswordField pfMaster = new JPasswordField();
            if (JOptionPane.showConfirmDialog(parent, new Object[]{"Ingrese la clave maestra (XXXX-XXXX-XXXX-XXXX):", pfMaster},
                    "Recuperación offline", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
                return;
            }
            char[] master = pfMaster.getPassword();
            try {
                byte[] salt = PasswordUtil.fromB64(store.recoverySaltB64);
                byte[] expected = PasswordUtil.fromB64(store.recoveryHashB64);
                byte[] calc = PasswordUtil.pbkdf2(master, salt);
                if (!PasswordUtil.constantTimeEquals(expected, calc)) {
                    registrarAuditoria("RECUPERACION_OFFLINE_FALLIDA");
                    JOptionPane.showMessageDialog(parent, "Clave maestra incorrecta.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                verificado = true;
                rotarClaveMaestra = true;
                registrarAuditoria("RECUPERACION_OFFLINE_OK");
            } finally {
                Arrays.fill(master, '\0');
            }
        }

        if (!verificado) return;

        Usuario admin = store.usuarios.stream().filter(u -> u.rol == Rol.ADMIN).findFirst().orElse(null);
        if (admin == null) return;

        JTextField txtNuevoUser = new JTextField(admin.username);
        JPasswordField pf1 = new JPasswordField();
        JPasswordField pf2 = new JPasswordField();

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Usuario admin actual:")); p.add(txtNuevoUser);
        p.add(new JLabel("Nueva contraseña (mín. 8):")); p.add(pf1);
        p.add(new JLabel("Repetir contraseña:")); p.add(pf2);

        if (JOptionPane.showConfirmDialog(parent, p, "Restablecer credenciales de administrador",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }

        String nuevoUser = txtNuevoUser.getText().trim().toLowerCase();
        char[] p1 = pf1.getPassword();
        char[] p2 = pf2.getPassword();
        try {
            if (nuevoUser.length() < 3 || !validarPasswordNueva(parent, p1, p2)) return;

            byte[] salt = PasswordUtil.newSalt();
            byte[] hash = PasswordUtil.pbkdf2(p1, salt);
            admin.username = nuevoUser;
            admin.saltB64 = PasswordUtil.b64(salt);
            admin.hashB64 = PasswordUtil.b64(hash);
            admin.intentosFallidos = 0;
            admin.bloqueadoHastaMs = 0;

            String nuevaMaestra = rotarClaveMaestra ? asignarNuevaClaveMaestra(store) : null;
            guardarStoreAtomico(store);

            if (nuevaMaestra != null) {
                mostrarClaveMaestraUnica(parent, nuevaMaestra);
            }
            JOptionPane.showMessageDialog(parent,
                    "Credenciales actualizadas. Usuario: " + admin.username,
                    "OK", JOptionPane.INFORMATION_MESSAGE);
        } finally {
            Arrays.fill(p1, '\0');
            Arrays.fill(p2, '\0');
        }
    }

    private static Usuario crearRegistroUsuario(String user, Rol rol, char[] pass) {
        byte[] salt = PasswordUtil.newSalt();
        byte[] hash = PasswordUtil.pbkdf2(pass, salt);
        Usuario u = new Usuario();
        u.username = user;
        u.rol = rol;
        u.saltB64 = PasswordUtil.b64(salt);
        u.hashB64 = PasswordUtil.b64(hash);
        return u;
    }

    private static boolean validarPasswordNueva(Component parent, char[] p1, char[] p2) {
        if (!Arrays.equals(p1, p2)) {
            JOptionPane.showMessageDialog(parent, "Las contraseñas no coinciden.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (p1.length < 8) {
            JOptionPane.showMessageDialog(parent, "Use al menos 8 caracteres.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private static String asignarNuevaClaveMaestra(AuthStore store) {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // Sin O/0 ni I/1 para evitar confusiones
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            if (i > 0 && i % 4 == 0) sb.append('-');
            sb.append(chars.charAt(RNG.nextInt(chars.length())));
        }
        String clave = sb.toString();
        byte[] salt = PasswordUtil.newSalt();
        byte[] hash = PasswordUtil.pbkdf2(clave.toCharArray(), salt);
        store.recoverySaltB64 = PasswordUtil.b64(salt);
        store.recoveryHashB64 = PasswordUtil.b64(hash);
        return clave;
    }

    private static void mostrarClaveMaestraUnica(Component parent, String clave) {
        JTextArea area = new JTextArea(
                "GUARDE ESTA CLAVE MAESTRA EN UN LUGAR SEGURO (NO SE MOSTRARÁ DE NUEVO):\n\n" +
                clave + "\n\n" +
                "Sirve para recuperar el acceso si olvida la contraseña y no hay internet."
        );
        area.setEditable(false);
        JOptionPane.showMessageDialog(parent, area, "Clave maestra de respaldo", JOptionPane.WARNING_MESSAGE);
    }

    private static Usuario buscarUsuario(AuthStore store, String username) {
        for (Usuario u : store.usuarios) {
            if (u.username != null && u.username.equalsIgnoreCase(username)) return u;
        }
        return null;
    }

    private static AuthStore cargarStore() throws IOException {
        String json = Files.readString(USERS_FILE, StandardCharsets.UTF_8);
        AuthStore store = GSON.fromJson(json, AuthStore.class);
        return (store != null) ? store : new AuthStore();
    }

    private static void guardarStoreAtomico(AuthStore store) throws IOException {
        Path tmp = USERS_FILE.resolveSibling("users.json.tmp");
        Files.writeString(tmp, GSON.toJson(store), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        Files.move(tmp, USERS_FILE, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void registrarAuditoria(String evento) {
        try {
            Files.createDirectories(AUDIT_FILE.getParent());
            String linea = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) + " | " + evento + System.lineSeparator();
            Files.writeString(AUDIT_FILE, linea, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {}
    }
}