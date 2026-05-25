package main;


import java.awt.EventQueue;
import javax.swing.JOptionPane;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.ImageIcon;
import java.awt.Font;
import javax.swing.SwingConstants;

import start.dashboard;

import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.JButton;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.Color;


public class login {

	private JFrame frame;
	private JTextField tfUsernme;
	private JPasswordField passwordField;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					login window = new login();
					window.frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the application.
	 */
	public login() {
		initialize();
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		frame = new JFrame();
		frame.setBounds(100, 100, 585, 427);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.getContentPane().setLayout(null);
		
		// Load the image as a classpath resource so it works in the IDE and in jars.
		java.net.URL imgUrl = login.class.getResource("background.jpg");
		ImageIcon image;
		
		if (imgUrl != null) {
			image = new ImageIcon(imgUrl);
		} else {
			// Fallback: try relative file path (helps during quick local testing)
			image = new ImageIcon("background.jpg");
			System.err.println("Warning: resource 'background.jpg' not found on classpath; using file path fallback.");
		}
		
		JLabel imgbg = new JLabel(image);
		imgbg.setBounds(0, 0, 279, 390);
		frame.getContentPane().add(imgbg);
		imgbg.setVisible(true);
		
		JLabel lblNewLabel = new JLabel("LOG IN");
		lblNewLabel.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel.setFont(new Font("Yu Gothic UI", Font.PLAIN, 30));
		lblNewLabel.setBounds(361, 99, 123, 47);
		frame.getContentPane().add(lblNewLabel);
		
		tfUsernme = new JTextField();
		tfUsernme.setFont(new Font("Yu Gothic UI", Font.PLAIN, 12));
		tfUsernme.setBounds(291, 183, 262, 29);
		frame.getContentPane().add(tfUsernme);
		tfUsernme.setColumns(10);
		
		passwordField = new JPasswordField();
		passwordField.setBounds(291, 238, 262, 29);
		frame.getContentPane().add(passwordField);
		
		JLabel lblNewLabel_1 = new JLabel("Email");
		lblNewLabel_1.setFont(new Font("Tahoma", Font.PLAIN, 13));
		lblNewLabel_1.setBounds(289, 168, 77, 12);
		frame.getContentPane().add(lblNewLabel_1);
		
		JLabel lblNewLabel_1_1 = new JLabel("Password");
		lblNewLabel_1_1.setFont(new Font("Tahoma", Font.PLAIN, 13));
		lblNewLabel_1_1.setBounds(289, 222, 77, 12);
		frame.getContentPane().add(lblNewLabel_1_1);
		
		
		JButton btnNewButton = new JButton("Log In");
		btnNewButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String username = tfUsernme.getText();
				String password = new String(passwordField.getPassword());
				
				boolean loginSuccess = database.login(username, password);
				
				if (loginSuccess) {
					JOptionPane.showMessageDialog(frame, "✅ Login successful!");
					dashboard.main(null);
					frame.dispose();
				} else {
					JOptionPane.showMessageDialog(frame, "❌ Invalid email or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
				}
				
			}
		});
		btnNewButton.setFont(new Font("Yu Gothic UI", Font.PLAIN, 13));
		btnNewButton.setBounds(361, 304, 123, 29);
		frame.getContentPane().add(btnNewButton);
		
		JLabel lblNewLabel_2 = new JLabel("<html><u>Do not have account, sign up</u></html>");
		lblNewLabel_2.setForeground(Color.BLUE);
		lblNewLabel_2.setFont(new Font("Tahoma", Font.PLAIN, 11));
		lblNewLabel_2.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				signup.main(null);
				frame.dispose();
			}
		});
		lblNewLabel_2.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_2.setBounds(334, 368, 185, 12);
		frame.getContentPane().add(lblNewLabel_2);
		
		
		

	}
}
