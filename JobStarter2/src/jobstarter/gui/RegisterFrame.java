package jobstarter.gui;

import java.awt.*;
import javax.swing.*;

import jobstarter.model.*;
import jobstarter.repository.*;
import jobstarter.service.*;

public class RegisterFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    
    private final UserRepository userRepository;
    private final UserService userService;

    private JTextField txtName;
    private JTextField txtEmail;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmPassword;
    private JComboBox<String> cmbRole;
    private JTextField txtProfession;
    private JTextField txtSkills;
    private JTextField txtLocation;

    public RegisterFrame() {
        userRepository = new UserRepository();
        userService = new UserService(userRepository);

        initComponents();
        
        setTitle("JobStarter - Register");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 500);
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        mainPanel.setBackground(new Color(245, 245, 245));

        JLabel titleLbl = new JLabel("Create Account");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setForeground(new Color(128, 0, 0));
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLbl);
        mainPanel.add(Box.createVerticalStrut(5));

        JLabel subLbl = new JLabel("Register as Student or Employer");
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLbl.setForeground(Color.GRAY);
        subLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(subLbl);
        mainPanel.add(Box.createVerticalStrut(20));

        txtName = new JTextField(20);
        txtEmail = new JTextField(20);
        txtPassword = new JPasswordField(20);
        txtConfirmPassword = new JPasswordField(20);
        txtProfession = new JTextField(20);
        txtSkills = new JTextField(20);
        txtLocation = new JTextField(20);

        cmbRole = new JComboBox<>(new String[]{"Student", "Employer"});
        cmbRole.setMaximumSize(new Dimension(200, 30));

        addFormField(mainPanel, "Full Name:", txtName);
        addFormField(mainPanel, "Email:", txtEmail);
        addFormField(mainPanel, "Password:", txtPassword);
        addFormField(mainPanel, "Confirm Password:", txtConfirmPassword);
        addFormField(mainPanel, "Role:", cmbRole);
        addFormField(mainPanel, "Profession:", txtProfession);
        addFormField(mainPanel, "Skills (comma-separated):", txtSkills);
        addFormField(mainPanel, "Location:", txtLocation);

        mainPanel.add(Box.createVerticalStrut(15));

        JButton registerBtn = new JButton("Register");
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.setMaximumSize(new Dimension(200, 35));
        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        registerBtn.setBackground(new Color(128, 0, 0));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.addActionListener(e -> registerUser());
        mainPanel.add(registerBtn);
        mainPanel.add(Box.createVerticalStrut(10));

        JButton loginBtn = new JButton("Already have an account? Login");
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(200, 30));
        loginBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        loginBtn.setForeground(new Color(0, 100, 200));
        loginBtn.setContentAreaFilled(false);
        loginBtn.setBorderPainted(false);
        loginBtn.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });
        mainPanel.add(loginBtn);

        add(mainPanel);
    }

    private void addFormField(JPanel parent, String label, JComponent field) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(350, 30));

        JLabel lbl = new JLabel(label);
        lbl.setPreferredSize(new Dimension(150, 25));
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        field.setMaximumSize(new Dimension(200, 25));

        row.add(lbl);
        row.add(Box.createHorizontalGlue());
        row.add(field);

        parent.add(row);
        parent.add(Box.createVerticalStrut(8));
    }

    private void registerUser() {
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword());
        String confirmPassword = new String(txtConfirmPassword.getPassword());
        String roleStr = (String) cmbRole.getSelectedItem();
        String profession = txtProfession.getText().trim();
        String skills = txtSkills.getText().trim();
        String location = txtLocation.getText().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters.", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (userService.findbyEmail(email)) {
            JOptionPane.showMessageDialog(this, "Email already registered.", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if(name.length() > 200 || email.length() > 200 || location.length() > 200 || skills.length() > 200 || profession.length() > 200) {
			JOptionPane.showMessageDialog(this, "Input fields cannot exceeds character limits.", 
				"Error", JOptionPane.ERROR_MESSAGE);
			return;
		}

        UserRole role = roleStr.equals("Employer") ? UserRole.EMPLOYER : UserRole.STUDENT;

        User newUser = new User();
        newUser.setName(name);
        newUser.setEmail(email);
        newUser.setRole(role);
        newUser.setProfession(profession);
        newUser.setSkills(skills);
        newUser.setLocation(location);

        if(!userService.register(newUser, password)) {
			JOptionPane.showMessageDialog(this, "Registration failed. Please try again.", 
				"Error", JOptionPane.ERROR_MESSAGE);
        	
        	return;
        }

        JOptionPane.showMessageDialog(this, "Registration successful!\nPlease login.", 
            "Success", JOptionPane.INFORMATION_MESSAGE);

        new LoginFrame();
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RegisterFrame::new);
    }
}
