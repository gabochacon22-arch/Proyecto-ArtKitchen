package vista.seguridad;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.*;

public class Dlg_Login extends JDialog {

    // Paleta ArtKitchen
    private static final Color AMBAR_PRINCIPAL = new Color(248, 166, 31); // #F8A61F
    private static final Color AMBAR_HOVER     = new Color(226, 146, 18);
    private static final Color OSCURO_TEXTO    = new Color(40, 40, 38);   // #282826
    private static final Color GRIS_SUBTEXTO   = new Color(120, 125, 133);
    private static final Color CAMPO_FONDO     = new Color(243, 244, 246);

    public enum Accion { INGRESAR, OLVIDE_CLAVE, CANCELAR }

    private Accion accionSeleccionada = Accion.CANCELAR;
    private final JTextField txtUsuario = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private BufferedImage bgImage;

    public Dlg_Login(Frame owner) {
        super(owner, "ArtKitchen - Acceso", true);
        try {
            bgImage = ImageIO.read(getClass().getResource("/imagenes/fondoCrearModulo.jpg"));
        } catch (Exception ignored) {}

        setSize(480, 560);
        setLocationRelativeTo(owner);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (bgImage != null) {
                    g2.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                    g2.setColor(new Color(28, 28, 26, 155)); // Oscurecimiento sutil
                    g2.fillRect(0, 0, getWidth(), getHeight());
                } else {
                    g2.setColor(new Color(48, 48, 45));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }

                // Tarjeta blanca con esquinas redondeadas
                int cardX = 55, cardY = 72, cardW = getWidth() - 110, cardH = getHeight() - 115;
                g2.setColor(new Color(0, 0, 0, 45));
                g2.fill(new RoundRectangle2D.Double(cardX + 3, cardY + 6, cardW, cardH, 34, 34));

                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(cardX, cardY, cardW, cardH, 34, 34));

                // Círculo superior sobresaliente (Avatar)
                int dia = 76;
                int cx = (getWidth() - dia) / 2;
                int cy = cardY - (dia / 2);

                g2.setColor(Color.WHITE);
                g2.fill(new Ellipse2D.Double(cx - 4, cy - 4, dia + 8, dia + 8));

                g2.setColor(AMBAR_PRINCIPAL);
                g2.fill(new Ellipse2D.Double(cx, cy, dia, dia));

                // Silueta de usuario dibujada en vector (nítida en cualquier resolución)
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawOval(cx + 27, cy + 17, 22, 22); // Cabeza
                g2.drawArc(cx + 18, cy + 43, 40, 26, 0, 180); // Hombros

                g2.dispose();
            }
        };

        int marginX = 90;
        int fieldW = 480 - (marginX * 2);

        JLabel lblTitulo = new JLabel("Bienvenido de nuevo", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(OSCURO_TEXTO);
        lblTitulo.setBounds(marginX, 128, fieldW, 32);
        root.add(lblTitulo);

        JLabel lblSub = new JLabel("ArtKitchen • Sistema de Despiece y Cotización", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(GRIS_SUBTEXTO);
        lblSub.setBounds(marginX, 160, fieldW, 18);
        root.add(lblSub);

        JLabel lblUser = new JLabel("Usuario *");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(OSCURO_TEXTO);
        lblUser.setBounds(marginX, 196, fieldW, 20);
        root.add(lblUser);

        txtUsuario.setBounds(marginX, 218, fieldW, 38);
        txtUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtUsuario.setBackground(CAMPO_FONDO);
        txtUsuario.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ingrese su usuario");
        txtUsuario.putClientProperty(FlatClientProperties.STYLE,
                "arc: 10; borderWidth: 1; borderColor: #E5E7EB; focusColor: #F8A61F; margin: 0,10,0,10;");
        root.add(txtUsuario);

        JLabel lblPass = new JLabel("Contraseña *");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPass.setForeground(OSCURO_TEXTO);
        lblPass.setBounds(marginX, 270, fieldW, 20);
        root.add(lblPass);

        txtPassword.setBounds(marginX, 292, fieldW, 38);
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtPassword.setBackground(CAMPO_FONDO);
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ingrese su contraseña");
        txtPassword.putClientProperty(FlatClientProperties.STYLE,
                "arc: 10; borderWidth: 1; borderColor: #E5E7EB; focusColor: #F8A61F; margin: 0,10,0,10; showRevealButton: true;");
        root.add(txtPassword);

        JButton btnAcceso = new JButton("Acceso");
        btnAcceso.setBounds(marginX, 355, fieldW, 42);
        btnAcceso.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAcceso.setForeground(OSCURO_TEXTO);
        btnAcceso.setBackground(AMBAR_PRINCIPAL);
        btnAcceso.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAcceso.putClientProperty(FlatClientProperties.STYLE,
                "arc: 12; borderWidth: 0; focusWidth: 0; hoverBackground: #E2A643;");
        btnAcceso.addActionListener(e -> {
            accionSeleccionada = Accion.INGRESAR;
            dispose();
        });
        root.add(btnAcceso);
        getRootPane().setDefaultButton(btnAcceso);

        JLabel lblOlvide = new JLabel("¿Se te olvidó tu contraseña?", SwingConstants.CENTER);
        lblOlvide.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblOlvide.setForeground(GRIS_SUBTEXTO);
        lblOlvide.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblOlvide.setBounds(marginX, 418, fieldW, 22);
        lblOlvide.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                lblOlvide.setForeground(AMBAR_HOVER);
                lblOlvide.setText("<html><u>¿Se te olvidó tu contraseña?</u></html>");
            }
            @Override
            public void mouseExited(MouseEvent e) {
                lblOlvide.setForeground(GRIS_SUBTEXTO);
                lblOlvide.setText("¿Se te olvidó tu contraseña?");
            }
            @Override
            public void mouseClicked(MouseEvent e) {
                accionSeleccionada = Accion.OLVIDE_CLAVE;
                dispose();
            }
        });
        root.add(lblOlvide);

        setContentPane(root);
    }

    public Accion getAccion() { return accionSeleccionada; }
    public String getUsuario() { return txtUsuario.getText().trim().toLowerCase(); }
    public char[] getPassword() { return txtPassword.getPassword(); }
}