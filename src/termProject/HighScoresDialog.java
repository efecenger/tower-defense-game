package termProject;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class HighScoresDialog extends JDialog {

	private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
			.withZone(ZoneId.systemDefault());

	public HighScoresDialog(JFrame owner) {
		super(owner, "High Scores", true);

		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setResizable(false);

		String user = Session.isLoggedIn() ? Session.getCurrentUser() : "guest";

		JPanel root = new JPanel();
		root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
		root.setBackground(new Color(18, 18, 22));
		root.setBorder(new EmptyBorder(18, 18, 18, 18));
		setContentPane(root);

		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(new Color(0, 170, 255));
		card.setBorder(new EmptyBorder(22, 26, 22, 26));
		card.setPreferredSize(new Dimension(560, 360));
		card.setMaximumSize(new Dimension(560, 360));
		card.setAlignmentX(Component.CENTER_ALIGNMENT);

		JLabel title = new JLabel("HIGH SCORES", SwingConstants.CENTER);
		title.setAlignmentX(Component.CENTER_ALIGNMENT);
		title.setForeground(Color.WHITE);
		title.setFont(new Font("Arial", Font.BOLD, 28));

		JLabel subtitle = new JLabel("Player: " + user, SwingConstants.CENTER);
		subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
		subtitle.setForeground(new Color(235, 235, 245));
		subtitle.setFont(new Font("Arial", Font.BOLD, 16));

		card.add(title);
		card.add(Box.createVerticalStrut(8));
		card.add(subtitle);
		card.add(Box.createVerticalStrut(18));

		// Her map için: skor + tarih
		for (MapData map : MapData.values()) {
			ScoreService.HighScoreEntry e = ScoreService.getBestEntryForUser(user, map);

			String scoreStr = (e == null) ? "0" : String.valueOf(e.score);
			String timeStr = (e == null) ? "-" : FMT.format(e.time);

			card.add(line(map.title + "  |  SCORE: " + scoreStr + "  |  " + timeStr));
			card.add(Box.createVerticalStrut(10));
		}

		card.add(Box.createVerticalStrut(10));

		var back = new MenuButton("BACK");
		back.setAlignmentX(Component.CENTER_ALIGNMENT);
		back.addActionListener(e -> dispose());
		card.add(back);

		root.add(card);

		pack();
		setLocationRelativeTo(owner);
	}

	private JLabel line(String txt) {
		JLabel l = new JLabel(txt, SwingConstants.CENTER);
		l.setAlignmentX(Component.CENTER_ALIGNMENT);
		l.setForeground(Color.WHITE);
		l.setFont(new Font("Arial", Font.BOLD, 16));
		return l;
	}
}
