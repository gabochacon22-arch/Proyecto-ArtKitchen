package vista.seguridad;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.seguridad.AuthService;
import modelo.seguridad.HardwareLock;

public class Dlg_GestionUsuarios extends JDialog {

    private final DefaultTableModel modeloUsuarios;
    private final JTable tablaUsuarios;

    private final DefaultTableModel modeloEquipos;
    private final JTable tablaEquipos;

    public Dlg_GestionUsuarios(Component parent) {
        super(SwingUtilities.getWindowAncestor(parent), "Administración de Acceso - ArtKitchen", ModalityType.APPLICATION_MODAL);
        setSize(680, 430);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JLabel header = new JLabel("  Administración de usuarios y equipos autorizados");
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));
        header.setOpaque(true);
        header.setBackground(new Color(248, 166, 31));
        header.setForeground(new Color(40, 40, 38));
        header.setPreferredSize(new Dimension(680, 42));
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        // --- Pestaña 1: Usuarios ---
        modeloUsuarios = new DefaultTableModel(new Object[]{"Usuario", "Rol", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaUsuarios = new JTable(modeloUsuarios);
        tablaUsuarios.setRowHeight(26);

        JPanel pnlUsuarios = new JPanel(new BorderLayout(6, 6));
        pnlUsuarios.add(new JScrollPane(tablaUsuarios), BorderLayout.CENTER);

        JPanel btnUsuarios = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        JButton btnNuevo = new JButton("Nuevo operador");
        JButton btnResetPass = new JButton("Cambiar contraseña");
        JButton btnDesbloquear = new JButton("Desbloquear");
        JButton btnEliminarUser = new JButton("Eliminar");

        btnNuevo.setBackground(new Color(248, 166, 31));
        btnNuevo.setFont(new Font("Segoe UI", Font.BOLD, 12));

        btnNuevo.addActionListener(e -> { AuthService.crearOperador(this); recargarTodo(); });
        btnResetPass.addActionListener(e -> {
            String u = filaSeleccionada(tablaUsuarios, modeloUsuarios, 0);
            if (u != null) { AuthService.cambiarPasswordUsuario(this, u); recargarTodo(); }
        });
        btnDesbloquear.addActionListener(e -> {
            String u = filaSeleccionada(tablaUsuarios, modeloUsuarios, 0);
            if (u != null) { AuthService.desbloquearUsuario(this, u); recargarTodo(); }
        });
        btnEliminarUser.addActionListener(e -> {
            String u = filaSeleccionada(tablaUsuarios, modeloUsuarios, 0);
            if (u != null) { AuthService.eliminarUsuario(this, u); recargarTodo(); }
        });

        btnUsuarios.add(btnNuevo);
        btnUsuarios.add(btnResetPass);
        btnUsuarios.add(btnDesbloquear);
        btnUsuarios.add(btnEliminarUser);
        pnlUsuarios.add(btnUsuarios, BorderLayout.SOUTH);

        // --- Pestaña 2: Equipos autorizados ---
        modeloEquipos = new DefaultTableModel(new Object[]{"Código de Equipo", "Descripción / PC", "Fecha registro"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaEquipos = new JTable(modeloEquipos);
        tablaEquipos.setRowHeight(26);

        JPanel pnlEquipos = new JPanel(new BorderLayout(6, 6));
        pnlEquipos.add(new JScrollPane(tablaEquipos), BorderLayout.CENTER);

        JPanel btnEquipos = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        JButton btnAgregarPc = new JButton("Autorizar código de PC");
        JButton btnRevocarPc = new JButton("Revocar equipo");

        btnAgregarPc.setBackground(new Color(248, 166, 31));
        btnAgregarPc.setFont(new Font("Segoe UI", Font.BOLD, 12));

        btnAgregarPc.addActionListener(e -> agregarEquipoManual());
        btnRevocarPc.addActionListener(e -> revocarEquipoSeleccionado());

        btnEquipos.add(btnAgregarPc);
        btnEquipos.add(btnRevocarPc);
        pnlEquipos.add(btnEquipos, BorderLayout.SOUTH);

        tabs.addTab("Usuarios", pnlUsuarios);
        tabs.addTab("Equipos autorizados", pnlEquipos);
        add(tabs, BorderLayout.CENTER);

        JPanel pnlPie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        pnlPie.add(btnCerrar);
        add(pnlPie, BorderLayout.SOUTH);

        recargarTodo();
    }

    private void agregarEquipoManual() {
        JTextField txtCodigo = new JTextField();
        JTextField txtNombre = new JTextField();
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Código (AK-XXXX-XXXX-XXXX):")); p.add(txtCodigo);
        p.add(new JLabel("Nombre o ubicación (ej. PC Diseño):")); p.add(txtNombre);

        if (JOptionPane.showConfirmDialog(this, p, "Autorizar computadora",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            HardwareLock.autorizarPorCodigo(txtCodigo.getText(), txtNombre.getText());
            AuthService.registrarAuditoria("EQUIPO_AUTORIZADO_REMOTO id=" + txtCodigo.getText().trim().toUpperCase());
            recargarTodo();
            JOptionPane.showMessageDialog(this, "Equipo autorizado. Espere unos segundos a que sincronice la nube.",
                    "OK", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void revocarEquipoSeleccionado() {
        String id = filaSeleccionada(tablaEquipos, modeloEquipos, 0);
        if (id == null) return;
        if (id.equalsIgnoreCase(HardwareLock.obtenerIdEquipo())) {
            JOptionPane.showMessageDialog(this, "No puede revocar el equipo que está usando actualmente.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "¿Revocar acceso al equipo " + id + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            HardwareLock.eliminarEquipo(id);
            AuthService.registrarAuditoria("EQUIPO_REVOCADO id=" + id);
            recargarTodo();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String filaSeleccionada(JTable tabla, DefaultTableModel mod, int col) {
        int row = tabla.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un registro de la tabla.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return String.valueOf(mod.getValueAt(row, col));
    }

    private void recargarTodo() {
        modeloUsuarios.setRowCount(0);
        long ahora = System.currentTimeMillis();
        for (AuthService.Usuario u : AuthService.listarUsuarios()) {
            String estado = (u.bloqueadoHastaMs > ahora) ? "Bloqueado" : "Activo";
            modeloUsuarios.addRow(new Object[]{u.username, u.rol.name(), estado});
        }

        modeloEquipos.setRowCount(0);
        List<HardwareLock.EquipoAutorizado> equipos = HardwareLock.listarEquipos();
        for (HardwareLock.EquipoAutorizado eq : equipos) {
            modeloEquipos.addRow(new Object[]{eq.idEquipo, eq.nombrePc, eq.fechaRegistro});
        }
    }
}