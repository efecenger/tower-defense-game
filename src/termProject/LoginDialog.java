package termProject;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class LoginDialog extends JDialog {

	public LoginDialog(JFrame owner) {
		super(owner, "Login / Register", true);

		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setResizable(false);

		// Ana panel (koyu arkaplan)
		JPanel root = new JPanel(new GridBagLayout());
		root.setBackground(new Color(18, 18, 22));
		root.setBorder(new EmptyBorder(18, 18, 18, 18));
		setContentPane(root);

		// Kart panel (formun olduğu yer)
		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(new Color(32, 32, 40));
		card.setBorder(new EmptyBorder(22, 26, 22, 26));
		card.setPreferredSize(new Dimension(520, 320));

		// Başlık
		JLabel title = new JLabel("LOGIN / REGISTER", SwingConstants.CENTER);
		title.setAlignmentX(Component.CENTER_ALIGNMENT);
		title.setForeground(Color.WHITE);
		title.setFont(new Font("Arial", Font.BOLD, 26));

		JLabel subtitle = new JLabel("Enter your username and password");
		subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
		subtitle.setForeground(new Color(190, 190, 205));
		subtitle.setFont(new Font("Arial", Font.PLAIN, 14));

		// Mesaj (hata vs.)
		JLabel msg = new JLabel(" ");
		msg.setAlignmentX(Component.CENTER_ALIGNMENT);
		msg.setForeground(new Color(255, 90, 90));
		msg.setFont(new Font("Arial", Font.PLAIN, 13));

		// Form panel
		JPanel form = new JPanel(new GridBagLayout());
		form.setOpaque(false);

		JTextField username = new JTextField();
		JPasswordField password = new JPasswordField();

		styleField(username);
		styleField(password);

		GridBagConstraints gc = new GridBagConstraints();
		gc.insets = new Insets(10, 8, 10, 8);
		gc.fill = GridBagConstraints.HORIZONTAL;

		JLabel lu = label("Username:");
		JLabel lp = label("Password:");

		gc.gridx = 0;
		gc.gridy = 0;
		gc.weightx = 0;
		form.add(lu, gc);

		gc.gridx = 1;
		gc.gridy = 0;
		gc.weightx = 1;
		form.add(username, gc);

		gc.gridx = 0;
		gc.gridy = 1;
		gc.weightx = 0;
		form.add(lp, gc);

		gc.gridx = 1;
		gc.gridy = 1;
		gc.weightx = 1;
		form.add(password, gc);

		// Butonlar
		JPanel buttons = new JPanel();
		buttons.setOpaque(false);
		buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));

		JButton btnRegister = new MenuButton("REGISTER");
		JButton btnLogin = new MenuButton("LOGIN");
		JButton btnCancel = new MenuButton("CANCEL");

		btnRegister.setPreferredSize(new Dimension(160, 52));
		btnLogin.setPreferredSize(new Dimension(140, 52));
		btnCancel.setPreferredSize(new Dimension(140, 52));

		buttons.add(btnRegister);
		buttons.add(Box.createHorizontalStrut(12));
		buttons.add(btnLogin);
		buttons.add(Box.createHorizontalStrut(12));
		buttons.add(btnCancel);

		// Aksiyonlar
		btnCancel.addActionListener(e -> dispose());

		btnRegister.addActionListener(e -> {
			try {
				String u = username.getText().trim();
				String p = new String(password.getPassword());
				UserService.register(u, p);
				Session.login(u);
				dispose();
			} catch (Exception ex) {
				msg.setText(ex.getMessage());
			}
		});

		btnLogin.addActionListener(e -> {
			try {
				String u = username.getText().trim();
				String p = new String(password.getPassword());
				if (UserService.login(u, p)) {
					Session.login(u);
					dispose();
				} else {
					msg.setText("Invalid username/password.");
				}
			} catch (Exception ex) {
				msg.setText(ex.getMessage());
			}
		});

		// Enter = Login
		getRootPane().setDefaultButton(btnLogin);

		// Dizilim
		card.add(title);
		card.add(Box.createVerticalStrut(6));
		card.add(subtitle);
		card.add(Box.createVerticalStrut(10));
		card.add(msg);
		card.add(Box.createVerticalStrut(14));
		card.add(form);
		card.add(Box.createVerticalStrut(18));
		card.add(buttons);

		root.add(card);

		pack();
		setLocationRelativeTo(owner);
	}

	private static JLabel label(String s) {
		JLabel l = new JLabel(s);
		l.setForeground(new Color(220, 220, 230));
		l.setFont(new Font("Arial", Font.BOLD, 14));
		return l;
	}

	private static void styleField(JTextField tf) {
		tf.setFont(new Font("Arial", Font.PLAIN, 16));
		tf.setForeground(Color.WHITE);
		tf.setCaretColor(Color.WHITE);
		tf.setBackground(new Color(24, 24, 30));
		tf.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0, 0, 0, 140), 2),
				BorderFactory.createEmptyBorder(10, 12, 10, 12)));
		tf.setPreferredSize(new Dimension(280, 42));
	}
}
