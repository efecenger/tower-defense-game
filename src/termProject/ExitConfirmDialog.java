package termProject;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class ExitConfirmDialog extends JDialog {

	private boolean confirmed = false;

	public ExitConfirmDialog(JFrame owner) {
		super(owner, "Exit Game", true);

		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setResizable(false);

		JPanel root = new JPanel(new GridBagLayout());
		root.setBackground(new Color(18, 18, 22));
		root.setBorder(new EmptyBorder(18, 18, 18, 18));
		setContentPane(root);

		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(new Color(32, 32, 40));
		card.setBorder(new EmptyBorder(26, 30, 26, 30));
		card.setPreferredSize(new Dimension(420, 220));

		JLabel title = new JLabel("EXIT GAME", SwingConstants.CENTER);
		title.setAlignmentX(Component.CENTER_ALIGNMENT);
		title.setForeground(Color.WHITE);
		title.setFont(new Font("Arial", Font.BOLD, 24));

		JLabel msg = new JLabel("Are you sure you want to exit?");
		msg.setAlignmentX(Component.CENTER_ALIGNMENT);
		msg.setForeground(new Color(200, 200, 215));
		msg.setFont(new Font("Arial", Font.PLAIN, 15));

		JPanel buttons = new JPanel();
		buttons.setOpaque(false);
		buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));

		JButton yes = new MenuButton("YES");
		JButton no = new MenuButton("NO");

		yes.setPreferredSize(new Dimension(140, 52));
		no.setPreferredSize(new Dimension(140, 52));

		buttons.add(yes);
		buttons.add(Box.createHorizontalStrut(14));
		buttons.add(no);

		yes.addActionListener(e -> {
			confirmed = true;
			dispose();
		});

		no.addActionListener(e -> dispose());

		card.add(title);
		card.add(Box.createVerticalStrut(14));
		card.add(msg);
		card.add(Box.createVerticalStrut(24));
		card.add(buttons);

		root.add(card);

		pack();
		setLocationRelativeTo(owner);
	}

	public boolean isConfirmed() {
		return confirmed;
	}
}
