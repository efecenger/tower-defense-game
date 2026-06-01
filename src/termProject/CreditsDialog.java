package termProject;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class CreditsDialog extends JDialog {

	public CreditsDialog(JFrame owner) {
		super(owner, "Credits", true);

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
		card.setPreferredSize(new Dimension(680, 480));

		JLabel title = new JLabel("CREDITS", SwingConstants.CENTER);
		title.setAlignmentX(Component.CENTER_ALIGNMENT);
		title.setForeground(Color.WHITE);
		title.setFont(new Font("Arial", Font.BOLD, 34));

		card.add(title);
		card.add(Box.createVerticalStrut(18));

		// --- content ---
		card.add(section("TOWER DEFENSE"));
		card.add(line("Developed by", true));
		card.add(line("Efe Cenger", false));

		card.add(Box.createVerticalStrut(18));

		card.add(line("Programming Language:", true));
		card.add(line("Java", false));

		card.add(Box.createVerticalStrut(10));

		card.add(line("Graphics & UI:", true));
		card.add(line("Java Swing", false));

		card.add(Box.createVerticalStrut(10));

		card.add(line("Game Assets:", true));
		card.add(line("Kenney.nl (free game assets)", false));

		card.add(Box.createVerticalStrut(18));

		card.add(line("Game Systems:", true));
		card.add(bullet("Wave System"));
		card.add(bullet("Tower & Enemy AI"));
		card.add(bullet("Health & Damage System"));
		card.add(bullet("Score & Highscore System"));
		card.add(bullet("Save System (CSV)"));

		card.add(Box.createVerticalStrut(18));

		card.add(line("Special Thanks:", true));
		card.add(bullet("OpenAI (ChatGPT) – development assistance"));
		card.add(bullet("Yeditepe University"));

		card.add(Box.createVerticalGlue());

		JLabel version = new JLabel("Version 1.0 • 2025");
		version.setAlignmentX(Component.CENTER_ALIGNMENT);
		version.setForeground(new Color(180, 180, 195));
		version.setFont(new Font("Arial", Font.PLAIN, 13));
		card.add(version);

		card.add(Box.createVerticalStrut(16));

		// BACK button (ı used my blue button here)
		var back = new MenuButton("BACK");
		back.setAlignmentX(Component.CENTER_ALIGNMENT);
		back.setPreferredSize(new Dimension(220, 56));
		back.addActionListener(e -> dispose());

		card.add(back);

		root.add(card);

		pack();
		setLocationRelativeTo(owner);
	}

	private static JLabel section(String txt) {
		JLabel l = new JLabel(txt, SwingConstants.CENTER);
		l.setAlignmentX(Component.CENTER_ALIGNMENT);
		l.setForeground(new Color(255, 255, 255, 230));
		l.setFont(new Font("Arial", Font.BOLD, 20));
		return l;
	}

	private static JLabel line(String txt, boolean dim) {
		JLabel l = new JLabel(txt);
		l.setAlignmentX(Component.CENTER_ALIGNMENT);
		l.setForeground(dim ? new Color(200, 200, 215) : new Color(235, 235, 245));
		l.setFont(new Font("Arial", dim ? Font.BOLD : Font.PLAIN, dim ? 15 : 15));
		return l;
	}

	private static JLabel bullet(String txt) {
		JLabel l = new JLabel("• " + txt);
		l.setAlignmentX(Component.CENTER_ALIGNMENT);
		l.setForeground(new Color(220, 220, 235));
		l.setFont(new Font("Arial", Font.PLAIN, 14));
		return l;
	}
}
