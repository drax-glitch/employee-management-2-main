import javax.swing.*;
import java.awt.*;

public class Register extends JFrame {
    public Register() {
        setTitle("New User Registration");
        setSize(400, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField nameField = new JTextField();
        JTextField idField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JTextField dobField = new JTextField();

        panel.add(new JLabel("Name:"));
        panel.add(nameField);

        panel.add(new JLabel("User ID:"));
        panel.add(idField);

        panel.add(new JLabel("Password:"));
        panel.add(passField);

        panel.add(new JLabel("DOB (dd/mm/yyyy):"));
        panel.add(dobField);

        JButton registerBtn = new JButton("Register");
        panel.add(registerBtn);

        add(panel);

        registerBtn.addActionListener(e -> {
            String name = nameField.getText();
            String id = idField.getText();
            String pass = new String(passField.getPassword());
            String dob = dobField.getText();

            JOptionPane.showMessageDialog(this,
                "User Registered!\nName: " + name + "\nID: " + id + "\nDOB: " + dob);
            dispose();
        });
    }
}

