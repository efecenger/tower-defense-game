package termProject;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class MainWindow extends JFrame {

	private final CardLayout cards = new CardLayout();
	private final JPanel root = new JPanel(cards);

	private final MainMenuPanel menuPanel;
	private final MapSelectPanel mapSelectPanel;
	private final GamePanel gamePanel;

	public MainWindow() {
		super("Tower Defense");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		menuPanel = new MainMenuPanel(this);
		mapSelectPanel = new MapSelectPanel(this);
		gamePanel = new GamePanel(this);

		root.add(menuPanel, "MENU");
		root.add(mapSelectPanel, "MAP_SELECT"); // ✅ EKLENDİ
		root.add(gamePanel, "GAME");

		setContentPane(root);
		pack();
		setResizable(false);
		setLocationRelativeTo(null);

		showMenu();
	}

	public void showMenu() {
		cards.show(root, "MENU");
		menuPanel.requestFocusInWindow();
	}

	public void showMapSelect() { // ✅ EKLENDİ
		cards.show(root, "MAP_SELECT");
		mapSelectPanel.requestFocusInWindow();
	}

	public void showGame() {
		cards.show(root, "GAME");
		gamePanel.onShow();
		gamePanel.requestFocusInWindow();
	}

	public void startGameWithMap(MapData map) { // ✅ EKLENDİ
		gamePanel.setMap(map); // GamePanel’de setMap olmalı
		showGame();
	}

	public void onStartClicked() {
		if (!Session.isLoggedIn()) {
			LoginDialog d = new LoginDialog(this);
			d.setVisible(true);
		}

		if (!Session.isLoggedIn()) {
			JOptionPane.showMessageDialog(this, "You must login to start.");
			return;
		}

		showMapSelect(); // ✅ ARTIK ÖNCE HARİTA SEÇ
	}

	public void onLoginClicked() {
		LoginDialog d = new LoginDialog(this);
		d.setVisible(true);
	}

	public void onScoresClicked() {
		HighScoresDialog d = new HighScoresDialog(this);
		d.setVisible(true);
	}

	public void onCreditsClicked() {
		CreditsDialog d = new CreditsDialog(this);
		d.setVisible(true);
	}

	public void onExitClicked() {
		ExitConfirmDialog d = new ExitConfirmDialog(this);
		d.setVisible(true);
		if (d.isConfirmed()) {
			System.exit(0);
		}
	}
}

