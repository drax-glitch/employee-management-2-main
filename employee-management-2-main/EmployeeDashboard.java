import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import com.toedter.calendar.JDateChooser;

public class EmployeeDashboard extends JFrame {
    private String username;

    public EmployeeDashboard(String username) {
        this.username = username;
        setTitle("Employee Dashboard - " + username);
        setSize(850, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setContentPane(new BackgroundPanel());

        JLabel title = new JLabel("Welcome, " + username + " (Employee)", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        add(title, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 25));
        buttonPanel.setOpaque(false);

        JButton profileBtn = createStyledButton("👤 View Profile");
        JButton attendanceBtn = createStyledButton("🕘 Mark Attendance");
        JButton leaveBtn = createStyledButton("📆 Apply Leave");
        JButton leaveStatusBtn = createStyledButton("📋 View Leave Status");
        JButton logoutBtn = createStyledButton("⬅️ Logout");

        buttonPanel.add(profileBtn);
        buttonPanel.add(attendanceBtn);
        buttonPanel.add(leaveBtn);
        buttonPanel.add(leaveStatusBtn);
        buttonPanel.add(logoutBtn);
        add(buttonPanel, BorderLayout.CENTER);

        // Button actions
        profileBtn.addActionListener(e -> openProfile());
        attendanceBtn.addActionListener(e -> openMarkAttendance());
        leaveBtn.addActionListener(e -> openLeaveRequest());
        leaveStatusBtn.addActionListener(e -> openLeaveStatus());
        logoutBtn.addActionListener(e -> {
            dispose();
            new lo().setVisible(true);
        });
    }

    // 🎨 Background same as Admin Dashboard
    class BackgroundPanel extends JPanel {
        private Image backgroundImage;

        public BackgroundPanel() {
            try {
                backgroundImage = new ImageIcon(getClass().getResource("/mg.jpg")).getImage();
            } catch (Exception e) {
                System.out.println("Background image not found.");
            }
            setLayout(new BorderLayout());
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null)
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setBackground(new Color(255, 255, 255, 220));
        button.setForeground(new Color(40, 40, 40));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 255), 2, true));
        button.setPreferredSize(new Dimension(200, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    // 👤 View Profile
    private void openProfile() {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT * FROM employees WHERE name = ? OR email = ?");
            stmt.setString(1, username);
            stmt.setString(2, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String info = """
                        Employee ID: %s
                        Name: %s
                        Department: %s
                        Position: %s
                        Salary: ₹%s
                        Email: %s
                        Phone: %s
                        DOB: %s
                        """.formatted(
                        rs.getString("emp_code"),
                        rs.getString("name"),
                        rs.getString("department"),
                        rs.getString("position"),
                        rs.getString("salary"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getDate("dob")
                );
                JOptionPane.showMessageDialog(this, info, "Employee Profile", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "❌ Employee not found in database!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + e.getMessage());
        }
    }

    // 🕘 Mark Attendance (max twice/day)
    private void openMarkAttendance() {
        String empCode = getEmployeeCode();
        if (empCode == null) {
            JOptionPane.showMessageDialog(this, "❌ Employee record not found!");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement countStmt = conn.prepareStatement(
                    "SELECT COUNT(*) AS count FROM attendance WHERE emp_code = ? AND login_date = CURDATE()");
            countStmt.setString(1, empCode);
            ResultSet rs = countStmt.executeQuery();
            rs.next();
            int count = rs.getInt("count");

            if (count >= 2) {
                JOptionPane.showMessageDialog(this, "⚠️ Attendance already marked twice today!");
            } else {
                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO attendance (emp_code, login_date, login_time, status) VALUES (?, CURDATE(), CURTIME(), 'Present')");
                stmt.setString(1, empCode);
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "✅ Attendance marked successfully!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
        }
    }

    // 📆 Apply Leave
    private void openLeaveRequest() {
        JDialog dialog = new JDialog(this, "Apply Leave", true);
        dialog.setSize(400, 300);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));
        dialog.setLocationRelativeTo(this);

        JLabel fromLbl = new JLabel("From Date:");
        JLabel toLbl = new JLabel("To Date:");
        JLabel reasonLbl = new JLabel("Reason:");

        JDateChooser fromDate = new JDateChooser();
        JDateChooser toDate = new JDateChooser();
        JTextField reasonField = new JTextField();
        JButton submitBtn = createStyledButton("Submit Leave");

        dialog.add(fromLbl); dialog.add(fromDate);
        dialog.add(toLbl); dialog.add(toDate);
        dialog.add(reasonLbl); dialog.add(reasonField);
        dialog.add(new JLabel()); dialog.add(submitBtn);

        submitBtn.addActionListener(e -> {
            if (fromDate.getDate() == null || toDate.getDate() == null || reasonField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "⚠️ Please fill all fields.");
                return;
            }

            String empCode = getEmployeeCode();
            if (empCode == null) {
                JOptionPane.showMessageDialog(dialog, "❌ Employee not found!");
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String from = sdf.format(fromDate.getDate());
            String to = sdf.format(toDate.getDate());
            String reason = reasonField.getText();

            try (Connection conn = DBConnection.getConnection()) {
                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO leave_requests (emp_code, from_date, to_date, reason, status) VALUES (?, ?, ?, ?, 'Pending')");
                stmt.setString(1, empCode);
                stmt.setString(2, from);
                stmt.setString(3, to);
                stmt.setString(4, reason);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(dialog, "✅ Leave applied successfully!");
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "❌ Error: " + ex.getMessage());
            }
        });

        dialog.setVisible(true);
    }

    // 📋 View Leave Status (✅ FIXED SCROLLABLE RESULTSET)
    private void openLeaveStatus() {
        JFrame frame = new JFrame("Leave Status");
        frame.setSize(600, 350);
        frame.setLocationRelativeTo(this);

        String[] columns = {"From Date", "To Date", "Reason", "Status"};
        Object[][] data;

        String empCode = getEmployeeCode();
        if (empCode == null) {
            JOptionPane.showMessageDialog(this, "❌ Employee not found!");
            return;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT from_date, to_date, reason, status FROM leave_requests WHERE emp_code = ?",
                     ResultSet.TYPE_SCROLL_INSENSITIVE,
                     ResultSet.CONCUR_READ_ONLY)) {

            stmt.setString(1, empCode);
            ResultSet rs = stmt.executeQuery();

            rs.last();
            int rowCount = rs.getRow();
            rs.beforeFirst();

            data = new Object[rowCount][4];
            int i = 0;
            while (rs.next()) {
                data[i][0] = rs.getDate("from_date");
                data[i][1] = rs.getDate("to_date");
                data[i][2] = rs.getString("reason");
                data[i][3] = rs.getString("status");
                i++;
            }

            JTable table = new JTable(data, columns);
            table.setFillsViewportHeight(true);
            table.setRowHeight(25);
            table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

            frame.add(new JScrollPane(table));
            frame.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
        }
    }

    // 🔍 Helper to get emp_code for logged-in user
    private String getEmployeeCode() {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT emp_code FROM employees WHERE name = ? OR email = ?");
            stmt.setString(1, username);
            stmt.setString(2, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getString("emp_code");
        } catch (Exception e) {
            System.out.println("Error fetching emp_code: " + e.getMessage());
        }
        return null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EmployeeDashboard("Debasis").setVisible(true));
    }
}

