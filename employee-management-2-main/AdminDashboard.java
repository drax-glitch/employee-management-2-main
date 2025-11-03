import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.*;
import java.sql.*;
import com.toedter.calendar.JDateChooser;
import java.text.SimpleDateFormat;

public class AdminDashboard extends JFrame {

    public AdminDashboard(String user) {
        setTitle("AdminDashboard - " + user);
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setContentPane(new BackgroundPanel());

        JLabel title = new JLabel("Welcome, " + user + " (Admin)", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        add(title, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 25));
        buttonPanel.setOpaque(false);

        JButton addBtn = createStyledButton("➕ Add Employee");
        JButton updateBtn = createStyledButton("✏️ Update Employee");
        JButton deleteBtn = createStyledButton("🗑 Delete Employee");
        JButton viewBtn = createStyledButton("📋 View Employees");
        JButton attendanceBtn = createStyledButton("📆 View Attendance");
        JButton leaveBtn = createStyledButton("🌴 Manage Leaves");
        JButton logoutBtn = createStyledButton("🚪 Logout"); // ✅ Added Logout button

        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(attendanceBtn);
        buttonPanel.add(leaveBtn);
        buttonPanel.add(logoutBtn); // ✅ Added

        add(buttonPanel, BorderLayout.CENTER);

        addBtn.addActionListener(e -> openAddEmployeeForm());
        updateBtn.addActionListener(e -> openUpdateEmployeeForm());
        deleteBtn.addActionListener(e -> openDeleteEmployeeForm());
        viewBtn.addActionListener(e -> openViewEmployees());
        attendanceBtn.addActionListener(e -> openAttendanceView());
        leaveBtn.addActionListener(e -> openLeaveManagement());
        logoutBtn.addActionListener(e -> logout()); // ✅ Added
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setBackground(new Color(255, 255, 255, 200));
        button.setForeground(new Color(40, 40, 40));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 255), 2, true));
        button.setPreferredSize(new Dimension(200, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    class BackgroundPanel extends JPanel {
        private Image backgroundImage;

        public BackgroundPanel() {
            try {
                backgroundImage = new ImageIcon(getClass().getResource("/mg.jpg")).getImage();
            } catch (Exception e) {
                System.out.println("Background image not found.");
            }
            setLayout(new BorderLayout());
            setPreferredSize(new Dimension(800, 500));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

    // 🚪 Logout
    private void logout() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            dispose(); // close dashboard

            // ✅ If you have a login form, reopen it here
            // new Login().setVisible(true);
            // Otherwise, just exit:
            JOptionPane.showMessageDialog(null, "You have been logged out successfully!");
        }
    }

    // Existing methods unchanged below this point
    private void openAddEmployeeForm() {
        JDialog dialog = new JDialog(this, "Add Employee", true);
        dialog.setSize(400, 480);
        dialog.setLayout(new GridLayout(10, 2, 10, 10));

        String empCode = generateEmployeeCode();
        JLabel empCodeLabel = new JLabel("Employee ID:");
        JTextField empCodeField = new JTextField(empCode);
        empCodeField.setEditable(false);

        JTextField nameField = new JTextField();
        JTextField departmentField = new JTextField();
        JTextField positionField = new JTextField();
        JTextField salaryField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JDateChooser dobChooser = new JDateChooser();
        dobChooser.setDateFormatString("yyyy-MM-dd");

        dialog.add(empCodeLabel); dialog.add(empCodeField);
        dialog.add(new JLabel("Name:")); dialog.add(nameField);
        dialog.add(new JLabel("Department:")); dialog.add(departmentField);
        dialog.add(new JLabel("Position:")); dialog.add(positionField);
        dialog.add(new JLabel("Salary:")); dialog.add(salaryField);
        dialog.add(new JLabel("Email:")); dialog.add(emailField);
        dialog.add(new JLabel("Phone:")); dialog.add(phoneField);
        dialog.add(new JLabel("Date of Birth:")); dialog.add(dobChooser);

        JButton submitBtn = createStyledButton("Submit");
        submitBtn.addActionListener(e -> {
            try {
                if (dobChooser.getDate() == null) {
                    JOptionPane.showMessageDialog(dialog, "❌ Please select a valid Date of Birth.");
                    return;
                }

                String dob = new SimpleDateFormat("yyyy-MM-dd").format(dobChooser.getDate());
                java.math.BigDecimal salaryValue;
                try {
                    salaryValue = new java.math.BigDecimal(salaryField.getText());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "❌ Please enter a valid salary amount.");
                    return;
                }

                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(
                             "INSERT INTO employees (emp_code, name, department, position, salary, email, phone, dob) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {

                    stmt.setString(1, empCode);
                    stmt.setString(2, nameField.getText());
                    stmt.setString(3, departmentField.getText());
                    stmt.setString(4, positionField.getText());
                    stmt.setBigDecimal(5, salaryValue);
                    stmt.setString(6, emailField.getText());
                    stmt.setString(7, phoneField.getText());
                    stmt.setDate(8, java.sql.Date.valueOf(dob));
                    stmt.executeUpdate();

                    JOptionPane.showMessageDialog(dialog, "✅ Employee added successfully!\nEmployee ID: " + empCode);
                    dialog.dispose();
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "❌ Error: " + ex.getMessage());
            }
        });

        dialog.add(new JLabel());
        dialog.add(submitBtn);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private String generateEmployeeCode() {
        String prefix = "EMP";
        int nextId = 1001;
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MAX(id) AS max_id FROM employees")) {
            if (rs.next()) nextId = rs.getInt("max_id") + 1;
        } catch (Exception e) {
            System.out.println("Error generating Employee ID: " + e.getMessage());
        }
        return prefix + nextId;
    }

    private void openDeleteEmployeeForm() {
        String empCode = JOptionPane.showInputDialog(this, "Enter Employee ID to delete (e.g., EMP1001):");
        if (empCode != null && !empCode.trim().isEmpty()) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM employees WHERE emp_code = ?")) {
                stmt.setString(1, empCode.trim());
                int rows = stmt.executeUpdate();
                JOptionPane.showMessageDialog(this,
                        (rows > 0) ? "✅ Employee deleted successfully!" : "⚠️ No employee found with that ID.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
            }
        }
    }

    private void openViewEmployees() {
        JFrame viewFrame = new JFrame("Employee List");
        viewFrame.setSize(900, 400);
        String[] columns = {"Employee ID", "Name", "Department", "Position", "Salary", "Email", "Phone", "DOB"};
        Object[][] data;

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
             ResultSet rs = stmt.executeQuery("SELECT emp_code, name, department, position, salary, email, phone, dob FROM employees")) {
            rs.last();
            int rowCount = rs.getRow();
            rs.beforeFirst();
            data = new Object[rowCount][8];
            int i = 0;
            while (rs.next()) {
                data[i][0] = rs.getString("emp_code");
                data[i][1] = rs.getString("name");
                data[i][2] = rs.getString("department");
                data[i][3] = rs.getString("position");
                data[i][4] = rs.getBigDecimal("salary");
                data[i][5] = rs.getString("email");
                data[i][6] = rs.getString("phone");
                data[i][7] = (rs.getDate("dob") != null) ? rs.getDate("dob").toString() : "N/A";
                i++;
            }
            JTable table = new JTable(data, columns);
            viewFrame.add(new JScrollPane(table));
            viewFrame.setLocationRelativeTo(this);
            viewFrame.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
        }
    }

    private void openAttendanceView() {
        JFrame frame = new JFrame("Employee Attendance");
        frame.setSize(800, 400);
        String[] columns = {"Employee ID", "Login Date", "Login Time", "Status"};
        Object[][] data;
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
             ResultSet rs = stmt.executeQuery("SELECT emp_code, login_date, login_time, status FROM attendance ORDER BY login_date DESC")) {
            rs.last();
            int rowCount = rs.getRow();
            rs.beforeFirst();
            data = new Object[rowCount][4];
            int i = 0;
            while (rs.next()) {
                data[i][0] = rs.getString("emp_code");
                data[i][1] = rs.getDate("login_date").toString();
                data[i][2] = rs.getTime("login_time").toString();
                data[i][3] = rs.getString("status");
                i++;
            }
            JTable table = new JTable(data, columns);
            frame.add(new JScrollPane(table));
            frame.setLocationRelativeTo(this);
            frame.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
        }
    }

    private void openLeaveManagement() {
        JFrame frame = new JFrame("Manage Leave Requests");
        frame.setSize(850, 400);
        frame.setLayout(new BorderLayout());

        String[] columns = {"ID", "Employee ID", "From Date", "To Date", "Reason", "Status", "Approve", "Reject"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, emp_code, from_date, to_date, reason, status FROM leave_requests")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("emp_code"),
                        rs.getDate("from_date"),
                        rs.getDate("to_date"),
                        rs.getString("reason"),
                        rs.getString("status"),
                        "Approve", "Reject"
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Error loading leaves: " + ex.getMessage());
        }

        table.getColumn("Approve").setCellRenderer(new ButtonRenderer());
        table.getColumn("Reject").setCellRenderer(new ButtonRenderer());
        table.getColumn("Approve").setCellEditor(new ButtonEditor(new JCheckBox(), "Approve"));
        table.getColumn("Reject").setCellEditor(new ButtonEditor(new JCheckBox(), "Reject"));

        frame.add(new JScrollPane(table), BorderLayout.CENTER);
        frame.setLocationRelativeTo(this);
        frame.setVisible(true);
    }

    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            setText((value == null) ? "" : value.toString());
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String actionType;
        private boolean clicked;
        private int leaveId;

        public ButtonEditor(JCheckBox checkBox, String actionType) {
            super(checkBox);
            this.actionType = actionType;
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int col) {
            leaveId = (int) table.getValueAt(row, 0);
            button.setText(actionType);
            clicked = true;
            return button;
        }

        public Object getCellEditorValue() {
            if (clicked) updateLeaveStatus(leaveId, actionType.equals("Approve") ? "Approved" : "Rejected");
            clicked = false;
            return actionType;
        }

        private void updateLeaveStatus(int id, String newStatus) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("UPDATE leave_requests SET status = ? WHERE id = ?")) {
                ps.setString(1, newStatus);
                ps.setInt(2, id);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(null, "Leave " + newStatus + " successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Error updating status: " + ex.getMessage());
            }
        }

        public boolean stopCellEditing() {
            clicked = false;
            return super.stopCellEditing();
        }
    }

    private void openUpdateEmployeeForm() {
        String empCode = JOptionPane.showInputDialog(this, "Enter Employee ID to update (e.g., EMP1001):");
        if (empCode == null || empCode.trim().isEmpty()) return;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM employees WHERE emp_code = ?")) {
            stmt.setString(1, empCode.trim());
            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, "⚠️ Employee not found!");
                return;
            }

            JDialog dialog = new JDialog(this, "Update Employee", true);
            dialog.setSize(400, 480);
            dialog.setLayout(new GridLayout(10, 2, 10, 10));

            JTextField nameField = new JTextField(rs.getString("name"));
            JTextField departmentField = new JTextField(rs.getString("department"));
            JTextField positionField = new JTextField(rs.getString("position"));
            JTextField salaryField = new JTextField(rs.getBigDecimal("salary").toString());
            JTextField emailField = new JTextField(rs.getString("email"));
            JTextField phoneField = new JTextField(rs.getString("phone"));
            JDateChooser dobChooser = new JDateChooser();
            dobChooser.setDateFormatString("yyyy-MM-dd");
            dobChooser.setDate(rs.getDate("dob"));

            dialog.add(new JLabel("Employee ID:")); dialog.add(new JLabel(empCode));
            dialog.add(new JLabel("Name:")); dialog.add(nameField);
            dialog.add(new JLabel("Department:")); dialog.add(departmentField);
            dialog.add(new JLabel("Position:")); dialog.add(positionField);
            dialog.add(new JLabel("Salary:")); dialog.add(salaryField);
            dialog.add(new JLabel("Email:")); dialog.add(emailField);
            dialog.add(new JLabel("Phone:")); dialog.add(phoneField);
            dialog.add(new JLabel("Date of Birth:")); dialog.add(dobChooser);

            JButton updateBtn = createStyledButton("Update");
            updateBtn.addActionListener(e -> {
                try {
                    String dob = new SimpleDateFormat("yyyy-MM-dd").format(dobChooser.getDate());
                    java.math.BigDecimal salaryValue = new java.math.BigDecimal(salaryField.getText());

                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE employees SET name=?, department=?, position=?, salary=?, email=?, phone=?, dob=? WHERE emp_code=?")) {
                        ps.setString(1, nameField.getText());
                        ps.setString(2, departmentField.getText());
                        ps.setString(3, positionField.getText());
                        ps.setBigDecimal(4, salaryValue);
                        ps.setString(5, emailField.getText());
                        ps.setString(6, phoneField.getText());
                        ps.setDate(7, java.sql.Date.valueOf(dob));
                        ps.setString(8, empCode);
                        ps.executeUpdate();
                        JOptionPane.showMessageDialog(dialog, "✅ Employee updated successfully!");
                        dialog.dispose();
                    }

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "❌ Error: " + ex.getMessage());
                }
            });

            dialog.add(new JLabel());
            dialog.add(updateBtn);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminDashboard("anurag_69").setVisible(true));
    }
}
