package termProject;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

public class MapSelectPanel extends JPanel {

	private final MainWindow window;

	public MapSelectPanel(MainWindow window) {
		this.window = window;

		setLayout(new BorderLayout());
		setBackground(new Color(18, 18, 22));
		setPreferredSize(new Dimension(1088, 704));

		// ORTA: Kaydırmalı preview alanı
		MapCarouselPanel carousel = new MapCarouselPanel();

		// ALT BAR (BACK / PLAY)
		JPanel bottom = new JPanel(new BorderLayout());
		bottom.setOpaque(false);
		bottom.setBorder(new EmptyBorder(16, 24, 18, 24));

		JButton back = new MenuButton("BACK");
		JButton play = new MenuButton("PLAY");

		back.addActionListener(e -> window.showMenu());
		play.addActionListener(e -> window.startGameWithMap(carousel.getSelectedMap()));

		bottom.add(back, BorderLayout.WEST);
		bottom.add(play, BorderLayout.EAST);

		add(carousel, BorderLayout.CENTER);
		add(bottom, BorderLayout.SOUTH);
	}

	/**
	 * Ortadaki büyük preview + sağ/sol ok ile kaydırma animasyonu.
	 */
	private static class MapCarouselPanel extends JPanel {
		private final MapData[] maps = { MapData.MAP_1, MapData.MAP_2, MapData.MAP_3 };

		private int current = 0; // ekranda görünen
		private int next = -1; // animasyonda hedef
		private int dir = 0; // -1 sola, +1 sağa
		private float t = 0f; // 0..1 anim progress
		private Timer anim;

		private final JButton leftArrow;
		private final JButton rightArrow;

		MapCarouselPanel() {
			setOpaque(false);
			setLayout(null); // okları elle

			leftArrow = arrowButton("<");
			rightArrow = arrowButton(">");

			leftArrow.addActionListener(e -> slide(-1));
			rightArrow.addActionListener(e -> slide(+1));

			add(leftArrow);
			add(rightArrow);
		}

		MapData getSelectedMap() {
			return maps[current];
		}

		private JButton arrowButton(String txt) {
			JButton b = new MenuButton(txt);
			b.setFont(new Font("Arial", Font.BOLD, 26));
			b.setPreferredSize(new Dimension(56, 56));
			b.setFocusPainted(false);
			return b;
		}


		@Override
		public void doLayout() {
			int w = getWidth();
			int h = getHeight();

			int btnW = 56;
			int btnH = 56;
			int y = (h - btnH) / 2;

			leftArrow.setBounds(24, y, btnW, btnH);
			rightArrow.setBounds(w - 24 - btnW, y, btnW, btnH);
		}

		private void slide(int direction) {
			if (anim != null && anim.isRunning()) {
				return;
			}

			int target = current + direction;
			if (target < 0) {
				target = maps.length - 1;
			}
			if (target >= maps.length) {
				target = 0;
			}

			next = target;
			dir = direction; // -1: left, +1: right
			t = 0f;

			anim = new Timer(16, e -> {
				t += 0.06f; // hız
				if (t >= 1f) {
					t = 1f;
					((Timer) e.getSource()).stop();
					current = next;
					next = -1;
					dir = 0;
				}
				repaint();
			});
			anim.start();
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);

			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			int panelW = getWidth();
			int panelH = getHeight();

			int frameW = 860;
			int frameH = 520;

			int baseX = (panelW - frameW) / 2;
			int baseY = (panelH - frameH) / 2;

			if (next == -1) {
				drawCard(g2, maps[current], baseX, baseY, frameW, frameH);
			} else {
				int distance = frameW + 40; // kartlar arası boşluk
				int shift = (int) (distance * t);

				// dir=+1: sağ ok -> current sola gider, next sağdan gelir
				int curX = baseX - (dir * shift);
				int nxtX = baseX + (dir * (distance - shift));

				drawCard(g2, maps[current], curX, baseY, frameW, frameH);
				drawCard(g2, maps[next], nxtX, baseY, frameW, frameH);
			}

			g2.dispose();
		}

		private void drawCard(Graphics2D g2, MapData map, int fx, int fy, int frameW, int frameH) {

			// mavi çerçeve
			g2.setColor(new Color(0, 170, 255));
			g2.fillRoundRect(fx, fy, frameW, frameH, 18, 18);

			// iç alan
			int pad = 18;
			int ix = fx + pad;
			int iy = fy + pad;
			int iw = frameW - pad * 2;
			int ih = frameH - pad * 2;

			// preview map çiz
			drawPreview(g2, map, ix, iy, iw, ih);

			// Highscore yazısı
			g2.setFont(new Font("Arial", Font.BOLD, 22));
			g2.setColor(Color.WHITE);
			String hs = "HIGHSCORE: " + ScoreService.getHighscore(map);
			g2.drawString(hs, fx + 24, fy + frameH - 22);
		}

		private int getFakeHighscore(MapData map) {

			String user = Session.isLoggedIn() ? Session.getCurrentUser() : "guest";
			return ScoreService.getHighscoreForUser(user, map);
		}


		private void drawPreview(Graphics2D g2, MapData map, int x, int y, int w, int h) {
			int[][] tiles = map.tiles;

			int rows = tiles.length;
			int cols = tiles[0].length;

			// "cover" mantığı: alanı tamamen dolduracak tile size seç
			double sx = (double) w / cols;
			double sy = (double) h / rows;
			int tsPreview = (int) Math.ceil(Math.max(sx, sy)); // max -> doldurur

			int mapW = cols * tsPreview;
			int mapH = rows * tsPreview;

			// ortala (taşabilir, clip ile kesilecek)
			int ox = x + (w - mapW) / 2;
			int oy = y + (h - mapH) / 2;

			// iç alanın dışına taşanı kes
			Shape oldClip = g2.getClip();
			g2.setClip(x, y, w, h);

			for (int r = 0; r < rows; r++) {
				for (int c = 0; c < cols; c++) {
					int idx = tiles[r][c];
					g2.drawImage(AssetManager.get(idx, tsPreview, tsPreview), ox + c * tsPreview, oy + r * tsPreview,
							null);
				}
			}

			g2.setClip(oldClip);
		}

	}
}

