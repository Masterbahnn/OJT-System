//package jobstarter.gui;
//
//import java.awt.EventQueue;
//
//import javax.swing.ImageIcon;
//import javax.swing.JFrame;
//import javax.swing.JLabel;
//import javax.swing.JPasswordField;
//import javax.swing.JButton;
//import java.awt.Font;
//import javax.swing.JTextField;
//import javax.swing.SwingConstants;
//import java.awt.event.MouseAdapter;
//import java.awt.event.MouseEvent;
//import java.awt.Color;
//import java.awt.event.ActionListener;
//import java.awt.event.ActionEvent;
//
//public class Signup {
//
//	private JFrame frame;
//	private JPasswordField passwordField;
//	private JTextField textField;
//	private JPasswordField passwordField_1;
//
//	/**
//	 * Launch the application.
//	 */
//	public static void main(String[] args) {
//		EventQueue.invokeLater(new Runnable() {
//			public void run() {
//				try {
//					Signup window = new Signup();
//					window.frame.setVisible(true);
//				} catch (Exception e) {
//					e.printStackTrace();
//				}
//			}
//		});
//	}
//
//	/**
//	 * Create the application.
//	 */
//	public Signup() {
//		initialize();
//	}
//	
//
//	/**
//	 * Initialize the contents of the frame.
//	 */
//	private void initialize() {
//		frame = new JFrame();
//		frame.getContentPane().setForeground(Color.LIGHT_GRAY);
//		frame.setBounds(100, 100, 987, 604);
//		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//		
//		// Load the image as a classpath resource so it works in the IDE and in jars.
//		java.net.URL imgUrl = LoginFrame.class.getResource("background.jpg");
//		ImageIcon image;
//				
//		if (imgUrl != null) {
//			image = new ImageIcon(imgUrl);
//		} else {
//			// Fallback: try relative file path (helps during quick local testing)
//			image = new ImageIcon("background.jpg");
//			System.err.println("Warning: resource 'background.jpg' not found on classpath; using file path fallback.");
//		}
//		frame.getContentPane().setLayout(null);
//		
//		JLabel imgbg = new JLabel(image);
//		imgbg.setBounds(-2, -1, 293, 397);
//		frame.getContentPane().add(imgbg);
//		
//		passwordField = new JPasswordField();
//		passwordField.setBounds(329, 215, 262, 29);
//		frame.getContentPane().add(passwordField);
//		
//		JButton btnSignUp = new JButton("Sign Up");
//		btnSignUp.addActionListener(new ActionListener() {
//			public void actionPerformed(ActionEvent e, Signup Login) {
//				String email = textField.getText();
//				String password = new String(passwordField.getPassword());
//				String confirmPassword = new String(passwordField_1.getPassword());
//				
//				if (!password.equals(confirmPassword)) {
//					javax.swing.JOptionPane.showMessageDialog(frame, "❌ Passwords do not match!", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
//					return;
//				}
//				
//				String resultMessage = database.createaccount(email, password);
//				javax.swing.JOptionPane.showMessageDialog(frame, resultMessage);
//				
//				if (resultMessage.startsWith("✅")) {
//					LoginFrame.main(null);
//					frame.dispose();
//				}
//				
//			}
//		});
//		btnSignUp.setFont(new Font("Yu Gothic UI", Font.PLAIN, 13));
//		btnSignUp.setBounds(399, 306, 123, 29);
//		frame.getContentPane().add(btnSignUp);
//		
//		JLabel lblNewLabel_1_1 = new JLabel("Password");
//		lblNewLabel_1_1.setFont(new Font("Tahoma", Font.PLAIN, 13));
//		lblNewLabel_1_1.setBounds(327, 199, 77, 12);
//		frame.getContentPane().add(lblNewLabel_1_1);
//		
//		textField = new JTextField();
//		textField.setFont(new Font("Yu Gothic UI", Font.PLAIN, 12));
//		textField.setColumns(10);
//		textField.setBounds(329, 160, 262, 29);
//		frame.getContentPane().add(textField);
//		
//		JLabel lblNewLabel_1 = new JLabel("Email");
//		lblNewLabel_1.setFont(new Font("Tahoma", Font.PLAIN, 13));
//		lblNewLabel_1.setBounds(327, 145, 77, 12);
//		frame.getContentPane().add(lblNewLabel_1);
//		
//		JLabel lblSignUp = new JLabel("SIGN UP");
//		lblSignUp.setHorizontalAlignment(SwingConstants.CENTER);
//		lblSignUp.setFont(new Font("Yu Gothic UI", Font.PLAIN, 30));
//		lblSignUp.setBounds(399, 76, 123, 47);
//		frame.getContentPane().add(lblSignUp);
//		
//		JLabel lblNewLabel_2 = new JLabel("<html><u>Already have account, log in</u><html>");
//		lblNewLabel_2.setForeground(Color.BLUE);
//		lblNewLabel_2.addMouseListener(new MouseAdapter() {
//			
//			public void mouseClicked(MouseEvent e) {
//				LoginFrame.main(null);
//				frame.dispose();
//			}
//		});
//		lblNewLabel_2.setHorizontalAlignment(SwingConstants.CENTER);
//		lblNewLabel_2.setFont(new Font("Tahoma", Font.PLAIN, 11));
//		lblNewLabel_2.setBounds(371, 374, 185, 12);
//		frame.getContentPane().add(lblNewLabel_2);
//		
//		JLabel lblNewLabel_1_1_1 = new JLabel("Confirm Password");
//		lblNewLabel_1_1_1.setFont(new Font("Tahoma", Font.PLAIN, 13));
//		lblNewLabel_1_1_1.setBounds(327, 251, 133, 12);
//		frame.getContentPane().add(lblNewLabel_1_1_1);
//		
//		passwordField_1 = new JPasswordField();
//		passwordField_1.setBounds(329, 267, 262, 29);
//		frame.getContentPane().add(passwordField_1);
//		imgbg.setVisible(true);
//	}
//}
