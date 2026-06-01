package termProject;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;

import javax.swing.JPanel;
import javax.swing.Timer;

public class GamePanel extends JPanel {

	private final MainWindow window;
	private final GameState state;
	private boolean gameOverShown = false;
	private MapData currentMapData;
	private MapData currentMap;
	private boolean paused = false;
	private boolean winShown = false;


	private Timer timer;
	private long lastNanos;

	// UI (Top tower bar)
	private TowerType selectedTower = TowerType.TOWER_1;
	private static final int TOWER_BASE_ASSET = 180;
	private final int ts;

	private boolean sellMode = false;
	private static final int SELL_ICON_ASSET = 287;

	public GamePanel(MainWindow window) {
		this.window = window;
		this.ts = 64;

		this.state = new GameState(ts);

		setPreferredSize(new Dimension(1088, 704));
		setBackground(new Color(18, 18, 22));
		setFocusable(true);

		// ESC
		addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {

					if (paused) {
						return;
					}

					pauseLoop();

					javax.swing.SwingUtilities.invokeLater(() -> {
						ExitConfirmDialog d = new ExitConfirmDialog(window);
						d.setVisible(true);

						if (d.isConfirmed()) {
							stopLoop(); // tamamen durdur
							paused = false;
							window.showMenu();
						} else {
							resumeLoop();
							requestFocusInWindow();
						}
					});
				}

			}
		});

		// mouse: topbar seçim ve tower koyma
		addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {

				// üst bar tıklamasıysa sadece seç tower koyma
				if (handleTopBarClick(e.getX(), e.getY())) {
					repaint();
					return;
				}

				int tx = e.getX() / ts;
				int ty = e.getY() / ts;

				if (sellMode) {
					state.sellTowerAt(tx, ty);

					repaint();
					return;
				}

				placeTower(tx, ty);
			}
		});
	}

	public void setMap(MapData map) {
		this.currentMap = map;
		state.setMap(map);
		repaint();
	}



	public void onShow() {

		gameOverShown = false;
		winShown = false;
		paused = false;


		state.resetForNewGame();
		startLoop();
		requestFocusInWindow();
	}

	private void startLoop() {
		stopLoop();
		lastNanos = System.nanoTime();
		timer = new Timer(16, e -> tick());
		timer.start();
	}

	private void stopLoop() {
		if (timer != null) {
			timer.stop();
			timer = null;
		}
	}

	private void tick() {
		long now = System.nanoTime();
		double dt = (now - lastNanos) / 1_000_000_000.0;
		lastNanos = now;

		state.tick(dt);

		// WIN kontrolü
		if (state.gameWin && !winShown) {
			winShown = true;
			stopLoop();

			javax.swing.SwingUtilities.invokeLater(() -> {
				String user = Session.isLoggedIn() ? Session.getCurrentUser() : "guest";

				// WIN de de skor kaydet
				ScoreService.recordScore(user, currentMap, state.score, state.kills);

				int hs = ScoreService.getHighscoreForUser(user, currentMap);

				WinDialog d = new WinDialog(window, state.kills, state.score, hs);
				d.setVisible(true);

				if (d.getResult() == WinDialog.Result.RESTART) {
					winShown = false;
					gameOverShown = false;
					state.resetForNewGame();
					startLoop();
					requestFocusInWindow();
				} else {
					window.showMenu();
				}
			});
		}

		// LOSE kontrolü
		if (state.gameOver && !gameOverShown) {
			gameOverShown = true;
			stopLoop();

			javax.swing.SwingUtilities.invokeLater(() -> {
				String user = Session.isLoggedIn() ? Session.getCurrentUser() : "guest";

				ScoreService.recordScore(user, currentMap, state.score, state.kills);

				int hs = ScoreService.getHighscoreForUser(user, currentMap);

				GameOverDialog d = new GameOverDialog(window, state.kills, state.score, hs);
				d.setVisible(true);

				if (d.getResult() == GameOverDialog.Result.RESTART) {
					gameOverShown = false;
					winShown = false;
					state.resetForNewGame();
					startLoop();
					requestFocusInWindow();
				} else {
					window.showMenu();
				}
			});
		}

		repaint();
	}




	private void placeTower(int tx, int ty) {
		if (selectedTower == null) {
			return;
		}
		state.placeTower(tx, ty, selectedTower);
	}

	private boolean handleTopBarClick(int mx, int my) {
		int w = getWidth();

		int slotSize = 54;
		int gap = 14;
		int slots = 5;
		int pad = 20;

		int barW = pad * 2 + (slotSize * slots) + (gap * (slots - 1));
		int barH = slotSize + 16;

		int barX = (w - barW) / 2;
		int barY = 10;

		if (mx < barX || mx > barX + barW || my < barY || my > barY + barH) {
			return false;
		}

		int startX = barX + pad;
		int y = barY + 8;

		for (int i = 0; i < slots; i++) {
			int x = startX + i * (slotSize + gap);

			if (mx >= x && mx <= x + slotSize && my >= y && my <= y + slotSize) {

				// son slot boş (ileride SELL)
				if (i == slots - 1) {
					sellMode = true;
					selectedTower = null;
					return true;
				}

				sellMode = false;
				selectedTower = TowerType.values()[i]; // 0..3
				return true;
			}
		}

		return true;
	}

	private void drawTopTowerBar(Graphics2D g2) {
		int w = getWidth();

		int slotSize = 54;
		int gap = 14;
		int slots = 5;
		int pad = 20;

		int barW = pad * 2 + (slotSize * slots) + (gap * (slots - 1));
		int barH = slotSize + 16;

		int barX = (w - barW) / 2;
		int barY = 10;

		g2.setColor(new Color(0, 170, 255, 220));
		g2.fillRoundRect(barX, barY, barW, barH, 18, 18);

		int startX = barX + pad;
		int y = barY + 8;

		TowerType[] types = TowerType.values();

		for (int i = 0; i < slots; i++) {
			int x = startX + i * (slotSize + gap);

			if (i == slots - 1) {
				boolean selected = sellMode;

				g2.setColor(selected ? new Color(255, 255, 255, 220) : new Color(0, 0, 0, 80));
				g2.fillRoundRect(x, y, slotSize, slotSize, 14, 14);

				g2.drawImage(AssetManager.get(SELL_ICON_ASSET, slotSize - 10, slotSize - 10), x + 5, y + 5, null);

				// alt yazı "SELL"
				g2.setFont(new Font("Arial", Font.BOLD, 12));
				g2.setColor(new Color(255, 255, 255, 220));


				continue;
			}


			TowerType type = types[i];
			boolean selected = (selectedTower == type);

			g2.setColor(selected ? new Color(255, 255, 255, 220) : new Color(0, 0, 0, 80));
			g2.fillRoundRect(x, y, slotSize, slotSize, 14, 14);

			g2.drawImage(AssetManager.get(type.topAsset, slotSize - 10, slotSize - 10), x + 5, y + 5, null);
		}
	}

	// GamePanel içine ekle
	private void drawEnemyHpBar(Graphics2D g2, EnemyBase e) {
		// hp sistemi yoksa çizme
		if (e.maxHp <= 0) {
			return;
		}

		double ratio = e.hp / e.maxHp;
		if (ratio < 0) {
			ratio = 0;
		}
		if (ratio > 1) {
			ratio = 1;
		}

		int barW = 44;
		int barH = 4;

		int yOffset = -34;
		if (e instanceof TankEnemy) {
			barW = 52;
			barH = 6;
			yOffset = -40;
		}

		int x = (int) (e.x - barW / 2);
		int y = (int) (e.y + yOffset);

		// Arkaplan
		g2.setColor(new java.awt.Color(0, 0, 0, 150));
		g2.fillRoundRect(x - 2, y - 2, barW + 4, barH + 4, 8, 8);

		// Kırmızı (eksik HP)
		g2.setColor(new java.awt.Color(190, 40, 40, 220));
		g2.fillRoundRect(x, y, barW, barH, 6, 6);

		// Yeşil (mevcut HP)
		int greenW = (int) Math.round(barW * ratio);
		g2.setColor(new java.awt.Color(60, 220, 90, 230));
		g2.fillRoundRect(x, y, greenW, barH, 6, 6);
	}

	private void drawTowerHpBar(Graphics2D g2, Tower t, int ts) {
		if (t.maxHp <= 0) {
			return;
		}

		double ratio = t.hp / t.maxHp;
		if (ratio < 0) {
			ratio = 0;
		}
		if (ratio > 1) {
			ratio = 1;
		}

		int barW = 46;
		int barH = 5;

		int px = t.tileX * ts;
		int py = t.tileY * ts;

		int x = px + ts / 2 - barW / 2;
		int y = py - 8; // tower üstü

		// arkaplan
		g2.setColor(new Color(0, 0, 0, 150));
		g2.fillRoundRect(x - 1, y - 1, barW + 2, barH + 2, 6, 6);

		// kırmızı (boş kısım)
		g2.setColor(new Color(180, 40, 40, 220));
		g2.fillRoundRect(x, y, barW, barH, 6, 6);

		// yeşil (mevcut HP)
		int greenW = (int) (barW * ratio);
		g2.setColor(new Color(60, 220, 90, 230));
		g2.fillRoundRect(x, y, greenW, barH, 6, 6);
	}

	private void pauseLoop() {
		paused = true;
		if (timer != null) {
			timer.stop();
		}
	}

	private void resumeLoop() {
		paused = false;
		if (timer != null) {
			timer.start(); // stopLoop yapmıyoruz
		}
		lastNanos = System.nanoTime(); // dt zıplamasın
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		if (state.map == null) {
			return;
		}

		// 1) map
		for (int r = 0; r < state.map.length; r++) {
			for (int c = 0; c < state.map[0].length; c++) {
				int idx = state.map[r][c];
				g.drawImage(AssetManager.get(idx, ts, ts), c * ts, r * ts, null);
			}
		}

		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		// 2) towers
		for (Tower t : state.towers) {
			int px = t.tileX * ts;
			int py = t.tileY * ts;

			// base (zemin)
			g2.drawImage(AssetManager.get(TOWER_BASE_ASSET, ts, ts), px, py, null);

			// üst parça (dönecek)
			int s = ts;
			var img = AssetManager.get(t.type.topAsset, s, s);

			double cx = px + ts / 2.0;
			double cy = py + ts / 2.0;

			AffineTransform old = g2.getTransform();
			g2.translate(cx, cy);

			// sprite yukarı baktığı için -PI/2 offset
			g2.rotate(t.angle - Math.PI / 2);

			g2.translate(-s / 2.0, -s / 2.0);

			g2.drawImage(img, 0, -12, null);
			g2.setTransform(old);

			drawTowerHpBar(g2, t, ts); // TOWER HP BAR

		}

		// 3) enemies + projectiles + shots
		for (EnemyBase e : state.enemies) {
			e.draw(g2);
			drawEnemyHpBar(g2, e); // HP bar
		}

		for (Projectile p : state.projectiles) {
			p.draw(g2);
		}
		for (TowerShot s : state.towerShots) {
			s.draw(g2);
		}

		// 4) top bar
		drawTopTowerBar(g2);

		// 5) HUD
		// normal HUD
		g.setColor(new Color(255, 255, 255, 190));
		g.setFont(new Font("Arial", Font.BOLD, 16));

		int hudX = 16;
		int hudY1 = 22;
		int lineGap = 18;

		g.drawString(
				"Player: " + (Session.isLoggedIn() ? Session.getCurrentUser() : "-") + " | Wave: "
						+ (Math.min(state.currentWave + 1, state.waves.size())) + "/" + state.waves.size(),
				hudX, hudY1);

		g.drawString(
				"Enemies: " + state.enemies.size() + " | ESC: Menu", hudX, hudY1 + lineGap);

		// Money + Score
		g.setFont(new Font("Arial", Font.BOLD, 20));
		g.setColor(new Color(255, 230, 120));

		g.drawString("Money: " + state.money + "$" + "   Score: " + state.score, hudX, hudY1 + lineGap * 2 + 4);

		// Sağ üst: Base HP (%)
		g.setFont(new Font("Arial", Font.BOLD, 22));
		g.setColor(Color.WHITE);

		String hpText = "%" + state.baseHp;

		Graphics2D g2d = (Graphics2D) g;
		int textW = g2d.getFontMetrics().stringWidth(hpText);

		int margin = 18;
		int x = getWidth() - textW - margin;
		int y = 28;

		g.drawString(hpText, x, y);

	}
}
