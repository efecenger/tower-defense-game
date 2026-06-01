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

public class GameOverDialog extends JDialog {

	public enum Result {
		LEAVE, RESTART
	}

	private Result result = Result.LEAVE;

	public GameOverDialog(JFrame owner, int kills, int score, int highScore) {
		super(owner, "Game Over", true);

		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setResizable(false);

		JPanel root = new JPanel(new GridBagLayout());
		root.setBackground(new Color(18, 18, 22));
		root.setBorder(new EmptyBorder(18, 18, 18, 18));
		setContentPane(root);

		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(new Color(0, 170, 255)); // mavi panel
		card.setBorder(new EmptyBorder(22, 26, 22, 26));
		card.setPreferredSize(new Dimension(460, 260));

		JLabel title = new JLabel("GAME OVER", SwingConstants.CENTER);
		title.setAlignmentX(Component.CENTER_ALIGNMENT);
		title.setForeground(Color.WHITE);
		title.setFont(new Font("Arial", Font.BOLD, 28));

		card.add(title);
		card.add(Box.createVerticalStrut(16));

		card.add(lineLabel("KILLS: " + kills));
		card.add(Box.createVerticalStrut(8));
		card.add(lineLabel("SCORE: " + score));
		card.add(Box.createVerticalStrut(8));
		card.add(lineLabel("HIGHSCORE: " + highScore));

		card.add(Box.createVerticalStrut(22));

		JPanel buttons = new JPanel();
		buttons.setOpaque(false);
		buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));

		JButton leave = new MenuButton("LEAVE");
		JButton restart = new MenuButton("RESTART");

		leave.setPreferredSize(new Dimension(160, 52));
		restart.setPreferredSize(new Dimension(160, 52));

		buttons.add(leave);
		buttons.add(Box.createHorizontalStrut(14));
		buttons.add(restart);

		leave.addActionListener(e -> {
			result = Result.LEAVE;
			dispose();
		});
		restart.addActionListener(e -> {
			result = Result.RESTART;
			dispose();
		});

		card.add(buttons);

		root.add(card);

		pack();
		setLocationRelativeTo(owner);
	}

	private JLabel lineLabel(String txt) {
		JLabel l = new JLabel(txt, SwingConstants.CENTER);
		l.setAlignmentX(Component.CENTER_ALIGNMENT);
		l.setForeground(Color.WHITE);
		l.setFont(new Font("Arial", Font.BOLD, 18));
		return l;
	}

	public Result getResult() {
		return result;
	}
}
