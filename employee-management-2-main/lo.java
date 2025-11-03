import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.*;
import java.sql.*;

public class lo extends JFrame {

    private JTextField userText;
    private JPasswordField passText;
    private JRadioButton adminBtn, empBtn;

    public lo() {
        setTitle("Employee Management - Login");
        setSize(600, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Background wallpaper
        JPanel bgPanel = new JPanel() {
            Image bgImage = new ImageIcon(getClass().getResource("/bg.jpg")).getImage();
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
            }
        };
        bgPanel.setLayout(new GridBagLayout());

        // Curved login panel
        JPanel loginPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight(), arc = 40;
                g2.setColor(new Color(0, 0, 0, 60));
                g2.fillRoundRect(5, 5, w, h, arc, arc);
                g2.setColor(new Color(50, 70, 90, 220));
                g2.fillRoundRect(0, 0, w - 5, h - 5, arc, arc);
            }
        };
        loginPanel.setOpaque(false);
        loginPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Welcome Back!");
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 28));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        loginPanel.add(title, gbc);

        // Role selection
        JLabel roleLabel = new JLabel("Login As:");
        roleLabel.setForeground(Color.WHITE);
        adminBtn = new JRadioButton("Admin");
        empBtn = new JRadioButton("Employee");
        ButtonGroup roleGroup = new ButtonGroup();
        roleGroup.add(adminBtn);
        roleGroup.add(empBtn);
        adminBtn.setOpaque(false);
        empBtn.setOpaque(false);
        adminBtn.setForeground(Color.WHITE);
        empBtn.setForeground(Color.WHITE);

        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rolePanel.setOpaque(false);
        rolePanel.add(roleLabel);
        rolePanel.add(adminBtn);
        rolePanel.add(empBtn);
        gbc.gridy = 1; gbc.gridwidth = 2;
        loginPanel.add(rolePanel, gbc);

        // Username & Password
        JLabel userLabel = new JLabel("Username");
        userLabel.setForeground(Color.WHITE);
        userText = new JTextField();
        userText.setBorder(new RoundedBorder(20));

        JLabel passLabel = new JLabel("Password");
        passLabel.setForeground(Color.WHITE);
        passText = new JPasswordField();
        passText.setBorder(new RoundedBorder(20));

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 2; loginPanel.add(userLabel, gbc);
        gbc.gridx = 1; loginPanel.add(userText, gbc);
        gbc.gridx = 0; gbc.gridy = 3; loginPanel.add(passLabel, gbc);
        gbc.gridx = 1; loginPanel.add(passText, gbc);

        // Login button
        JButton loginButton = new JButton("Login");
        loginButton.setBorder(new RoundedBorder(25));
        loginButton.setBackground(new Color(33, 150, 243));
        loginButton.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        loginPanel.add(loginButton, gbc);

        // Bottom links
        JPanel bottomLinks = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        bottomLinks.setOpaque(false);
        JLabel signUpLabel = new JLabel("<html><u>Sign up</u></html>");
        JLabel forgotLabel = new JLabel("<html><u>Forgot password?</u></html>");
        signUpLabel.setForeground(Color.LIGHT_GRAY);
        forgotLabel.setForeground(Color.LIGHT_GRAY);
        signUpLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        bottomLinks.add(signUpLabel);
        bottomLinks.add(forgotLabel);
        gbc.gridy = 5;
        loginPanel.add(bottomLinks, gbc);

        // Actions
        loginButton.addActionListener(e -> loginUser());

        // ✅ Open Sign-Up form
        signUpLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                openSignUpForm();
            }
        });

        // ✅ Open Forgot Password form
        forgotLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                openForgotPasswordForm();
            }
        });

        bgPanel.add(loginPanel);
        add(bgPanel);
    }

    // -------------------- LOGIN METHOD --------------------
    private void loginUser() {
        String username = userText.getText().trim();
        String password = new String(passText.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password!");
            return;
        }

        if (!adminBtn.isSelected() && !empBtn.isSelected()) {
            JOptionPane.showMessageDialog(this, "Please select a role (Admin or Employee)!");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM users WHERE username=? AND password=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");

                if (adminBtn.isSelected() && role.equalsIgnoreCase("admin")) {
                    JOptionPane.showMessageDialog(this, "✅ Admin Login Successful!");
                    new AdminDashboard(username).setVisible(true);
                    dispose();
                } else if (empBtn.isSelected() && role.equalsIgnoreCase("employee")) {
                    JOptionPane.showMessageDialog(this, "✅ Employee Login Successful!");
                    markAttendance(username);
                    new EmployeeDashboard(username).setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "⚠️ Role mismatch! Please select the correct role.");
                }

            } else {
                JOptionPane.showMessageDialog(this, "❌ Invalid username or password!");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    // -------------------- ATTENDANCE --------------------
    private void markAttendance(String username) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement empStmt = conn.prepareStatement(
                    "SELECT emp_code FROM employees WHERE name = ? OR email = ?"
            );
            empStmt.setString(1, username);
            empStmt.setString(2, username);
            ResultSet rs = empStmt.executeQuery();

            if (rs.next()) {
                String empCode = rs.getString("emp_code");

                PreparedStatement checkStmt = conn.prepareStatement(
                        "SELECT * FROM attendance WHERE emp_code = ? AND login_date = CURDATE()"
                );
                checkStmt.setString(1, empCode);
                ResultSet check = checkStmt.executeQuery();

                if (!check.next()) {
                    PreparedStatement stmt = conn.prepareStatement(
                            "INSERT INTO attendance (emp_code, login_date, login_time, status) VALUES (?, CURDATE(), CURTIME(), 'Present')"
                    );
                    stmt.setString(1, empCode);
                    stmt.executeUpdate();
                    System.out.println("✅ Attendance marked for " + empCode);
                } else {
                    System.out.println("ℹ️ Attendance already marked for today.");
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // -------------------- SIGN UP FORM --------------------
    private void openSignUpForm() {
        JDialog dialog = new JDialog(this, "Sign Up", true);
        dialog.setSize(400, 500);
        dialog.setLayout(new GridLayout(8, 2, 10, 10));
        dialog.setLocationRelativeTo(this);

        JTextField username = new JTextField();
        JTextField email = new JTextField();
        JTextField mobile = new JTextField();
        JTextField empId = new JTextField();
        JPasswordField password = new JPasswordField();
        JTextField otpField = new JTextField();
        JButton sendOtpBtn = new JButton("Send OTP");
        JButton submitBtn = new JButton("Verify & Register");

        dialog.add(new JLabel("Username:")); dialog.add(username);
        dialog.add(new JLabel("Email:")); dialog.add(email);
        dialog.add(new JLabel("Mobile:")); dialog.add(mobile);
        dialog.add(new JLabel("Employee ID:")); dialog.add(empId);
        dialog.add(new JLabel("Password:")); dialog.add(password);
        dialog.add(sendOtpBtn); dialog.add(otpField);
        dialog.add(new JLabel()); dialog.add(submitBtn);

        final int[] otp = {0};

        sendOtpBtn.addActionListener(e -> {
            otp[0] = new Random().nextInt(900000) + 100000;
            JOptionPane.showMessageDialog(dialog, "OTP sent to email (simulated): " + otp[0]);
        });

        submitBtn.addActionListener(e -> {
            try {
                if (Integer.parseInt(otpField.getText().trim()) == otp[0]) {
                    Connection conn = DBConnection.getConnection();
                    PreparedStatement stmt = conn.prepareStatement(
                            "INSERT INTO users (username, email, mobile, emp_id, password, role) VALUES (?, ?, ?, ?, ?, 'employee')");
                    stmt.setString(1, username.getText());
                    stmt.setString(2, email.getText());
                    stmt.setString(3, mobile.getText());
                    stmt.setString(4, empId.getText());
                    stmt.setString(5, new String(password.getPassword()));
                    stmt.executeUpdate();
                    conn.close();
                    JOptionPane.showMessageDialog(dialog, "✅ Registration Successful!");
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "❌ Invalid OTP!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });

        dialog.setVisible(true);
    }

    // -------------------- FORGOT PASSWORD FORM --------------------
    private void openForgotPasswordForm() {
        JDialog dialog = new JDialog(this, "Forgot Password", true);
        dialog.setSize(400, 450);
        dialog.setLayout(new GridLayout(7, 2, 10, 10));
        dialog.setLocationRelativeTo(this);

        JTextField username = new JTextField();
        JTextField email = new JTextField();
        JTextField empId = new JTextField();
        JTextField otpField = new JTextField();
        JPasswordField newPass = new JPasswordField();
        JButton sendOtpBtn = new JButton("Send OTP");
        JButton resetBtn = new JButton("Verify & Reset");

        dialog.add(new JLabel("Username:")); dialog.add(username);
        dialog.add(new JLabel("Email:")); dialog.add(email);
        dialog.add(new JLabel("Employee ID:")); dialog.add(empId);
        dialog.add(sendOtpBtn); dialog.add(otpField);
        dialog.add(new JLabel("New Password:")); dialog.add(newPass);
        dialog.add(new JLabel()); dialog.add(resetBtn);

        final int[] otp = {0};

        sendOtpBtn.addActionListener(e -> {
            otp[0] = new Random().nextInt(900000) + 100000;
            JOptionPane.showMessageDialog(dialog, "OTP sent to email (simulated): " + otp[0]);
        });

        resetBtn.addActionListener(e -> {
            try {
                if (Integer.parseInt(otpField.getText().trim()) == otp[0]) {
                    Connection conn = DBConnection.getConnection();
                    PreparedStatement stmt = conn.prepareStatement(
                            "UPDATE users SET password=? WHERE username=? AND email=? AND emp_id=?");
                    stmt.setString(1, new String(newPass.getPassword()));
                    stmt.setString(2, username.getText());
                    stmt.setString(3, email.getText());
                    stmt.setString(4, empId.getText());
                    int rows = stmt.executeUpdate();
                    conn.close();
                    if (rows > 0) {
                        JOptionPane.showMessageDialog(dialog, "✅ Password reset successfully!");
                        dialog.dispose();
                    } else {
                        JOptionPane.showMessageDialog(dialog, "❌ No matching user found!");
                    }
                } else {
                    JOptionPane.showMessageDialog(dialog, "❌ Invalid OTP!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });

        dialog.setVisible(true);
    }

    // -------------------- ROUNDED BORDER CLASS --------------------
    class RoundedBorder extends LineBorder {
        private int radius;
        RoundedBorder(int radius) {
            super(Color.LIGHT_GRAY, 1, true);
            this.radius = radius;
        }
        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(this.thickness + radius / 2, this.thickness + 10,
                    this.thickness + radius / 2, this.thickness + 10);
        }
    }

    // -------------------- MAIN --------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new lo().setVisible(true));
    }
}
