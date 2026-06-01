package termProject;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;


public class MainMenuPanel extends JPanel {

	private final List<Decoration> decorations = new ArrayList<>();

	private final JPanel card;

	public MainMenuPanel(MainWindow window) {
		setLayout(new GridBagLayout());
		setBackground(new Color(18, 18, 22));

		setOpaque(true);
		setPreferredSize(new Dimension(1088, 704));

		card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(new Color(32, 32, 40));
		card.setOpaque(false);
		card.setBorder(new EmptyBorder(40, 60, 40, 60));
		card.setPreferredSize(new Dimension(650, 520));
		card.setMaximumSize(new Dimension(650, 520));

		OutlinedLabel title = new OutlinedLabel("TOWER DEFENSE");
		title.setFont(new Font("Arial", Font.BOLD, 60));
		title.setAlignmentX(Component.CENTER_ALIGNMENT);


		// JLabel subtitle = new JLabel("Main Menu");
		// subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
		// subtitle.setForeground(new Color(200, 200, 210));

		card.add(title);
		card.add(Box.createVerticalStrut(10));
		// card.add(subtitle);
		card.add(Box.createVerticalStrut(35));

		JButton start = bigButton("START");
		JButton login = bigButton("LOGIN / REGISTER");
		JButton scores = bigButton("HIGH SCORES");
		JButton credits = bigButton("CREDITS");
		JButton exit = bigButton("EXIT");

		card.add(start);
		card.add(Box.createVerticalStrut(12));
		card.add(login);
		card.add(Box.createVerticalStrut(12));
		card.add(scores);
		card.add(Box.createVerticalStrut(12));
		card.add(credits);
		card.add(Box.createVerticalStrut(12));
		card.add(exit);

		start.addActionListener(e -> window.onStartClicked());
		login.addActionListener(e -> window.onLoginClicked());
		scores.addActionListener(e -> window.onScoresClicked());
		credits.addActionListener(e -> window.onCreditsClicked());
		exit.addActionListener(e -> window.onExitClicked());

		add(card);

		decorations.add(new Decoration(0, 0, 130));
		decorations.add(new Decoration(3, 0, 136));
		decorations.add(new Decoration(8, 0, 130));
		decorations.add(new Decoration(9, 0, 134));
		decorations.add(new Decoration(16, 9, 136));
		decorations.add(new Decoration(16, 0, 137));
		decorations.add(new Decoration(0, 4, 134));
		decorations.add(new Decoration(0, 10, 132));
		decorations.add(new Decoration(12, 4, 137));

	}

	private JButton bigButton(String text) {
		JButton b = new MenuButton(text);
		b.setAlignmentX(Component.CENTER_ALIGNMENT);
		return b;
	}


	// 17 x 11
	private final int[][] backgroundMap = {
			{ 124, 124, 124, 124, 124, 124, 124, 124, 124, 124, 124, 124, 124, 124, 124, 124, 124 },
			{ 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 71, 124 },
			{ 93, 93, 93, 93, 93, 93, 93, 93, 93, 93, 93, 93, 93, 93, 93, 94, 124 },
			{ 116, 116, 116, 116, 116, 116, 116, 116, 116, 116, 116, 116, 116, 73, 93, 94, 124 },
			{ 124, 124, 124, 124, 124, 124, 124, 124, 124, 124, 124, 124, 124, 92, 93, 94, 124 },
			{ 124, 69, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 96, 93, 94, 124 },
			{ 124, 92, 93, 93, 93, 93, 93, 93, 93, 93, 93, 93, 93, 93, 93, 94, 124 },
			{ 124, 92, 93, 72, 116, 116, 116, 116, 116, 116, 116, 116, 116, 116, 116, 117, 124 },
			{ 124, 92, 93, 94, 124, 124, 124, 124, 124, 124, 124, 124, 124, 124, 124, 124, 124 },
			{ 124, 92, 93, 95, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70 },
			{ 124, 92, 93, 93, 93, 93, 93, 93, 93, 93, 93, 93, 93, 93, 93, 93, 93 } };




	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		int ts = 64;

		try {

			for (int r = 0; r < backgroundMap.length; r++) {
				for (int c = 0; c < backgroundMap[0].length; c++) {
					int idx = backgroundMap[r][c];
					g.drawImage(AssetManager.get(idx, ts, ts), c * ts, r * ts, null);
				}
			}


			for (Decoration d : decorations) {
				int px = d.tileX * ts;
				int py = d.tileY * ts;

				g.drawImage(AssetManager.get(d.assetIndex, ts, ts), px, py - 16, null);
			}

		} catch (Exception ex) {
			ex.printStackTrace();
			g.setColor(Color.RED);
			g.drawString("PAINT ERROR: " + ex.getMessage(), 20, 20);
		}
	}








}
