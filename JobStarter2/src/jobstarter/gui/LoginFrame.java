package jobstarter.gui;


import java.awt.*;
import javax.swing.*;

import jobstarter.model.User;
import jobstarter.repository.UserRepository;
import jobstarter.service.UserService;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class LoginFrame extends JFrame {
	
	public static User loggedUser;

    private static final long serialVersionUID = 1L;

    private final UserRepository userRepository;
    private final UserService userService;

    private JTextField txtEmail;
    private JPasswordField txtPassword;

    public LoginFrame() {
        userRepository = new UserRepository();
        userService = new UserService(userRepository);

        initComponents();

        setTitle("JobStarter - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 400);
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        mainPanel.setBackground(new Color(245, 245, 245));
        mainPanel.setLayout(null);

        JLabel titleLbl = new JLabel("LOGIN");
        titleLbl.setBounds(174, 30, 87, 38);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLbl.setForeground(new Color(128, 0, 0));
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLbl);

        JLabel subLbl = new JLabel("Student OJT Employment System");
        subLbl.setBounds(130, 68, 174, 16);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLbl.setForeground(Color.GRAY);
        subLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(subLbl);

        JLabel emailLbl = new JLabel("Email:");
        emailLbl.setBounds(42, 84, 350, 18);
        emailLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        mainPanel.add(emailLbl);

        txtEmail = new JTextField(20);
        txtEmail.setBounds(42, 102, 350, 30);
        txtEmail.setMaximumSize(new Dimension(350, 30));
        mainPanel.add(txtEmail);

        JLabel passwordLbl = new JLabel("Password:");
        passwordLbl.setBounds(42, 132, 350, 18);
        passwordLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        mainPanel.add(passwordLbl);

        txtPassword = new JPasswordField(20);
        txtPassword.setBounds(42, 150, 350, 30);
        txtPassword.setMaximumSize(new Dimension(350, 30));
        mainPanel.add(txtPassword);

        JButton loginBtn = new JButton("Login");
        loginBtn.addActionListener(new ActionListener() {
        	public void actionPerformed(ActionEvent e) {
        		login();
        	}
        });
        loginBtn.setBounds(42, 213, 350, 40);
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(350, 40));
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setBackground(new Color(128, 0, 0));
        loginBtn.setForeground(Color.WHITE);
        mainPanel.add(loginBtn);

        JButton registerBtn = new JButton("Don't have an account? Register");
        registerBtn.setBounds(42, 245, 350, 30);
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.setMaximumSize(new Dimension(350, 30));
        registerBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        registerBtn.setForeground(new Color(0, 100, 200));
        registerBtn.setContentAreaFilled(false);
        registerBtn.setBorderPainted(false);
        registerBtn.addActionListener(e -> {
            new RegisterFrame();
            dispose();
        });
        mainPanel.add(registerBtn);

        getContentPane().add(mainPanel);
    }

    private void login() {
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter email and password.",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User user = null;
        user = userService.login(email, password); // fixed lowercase
        

        if (user != null) {
            JOptionPane.showMessageDialog(this,
                "Login successful!\nWelcome, " + user.getName(),
                "Success", JOptionPane.INFORMATION_MESSAGE);
            
            loggedUser = user; // Store the logged-in user
            SwingUtilities.invokeLater(() -> new MainFrame());
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                "Invalid email or password.",
                "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
