package termProject;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;

public class MenuButton extends JButton {

	private boolean hover = false;
	private boolean pressed = false;

	public MenuButton(String text) {
		super(text);
		setOpaque(false);
		setContentAreaFilled(false);
		setBorderPainted(false);
		setFocusPainted(false);
		setForeground(Color.WHITE);
		setFont(new Font("Arial", Font.BOLD, 20));
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		setMargin(new Insets(12, 18, 12, 18));

		addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				hover = true;
				repaint();
			}

			@Override
			public void mouseExited(MouseEvent e) {
				hover = false;
				pressed = false;
				repaint();
			}

			@Override
			public void mousePressed(MouseEvent e) {
				pressed = true;
				repaint();
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				pressed = false;
				repaint();
			}
		});
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(360, 58);
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		int w = getWidth();
		int h = getHeight();
		int arc = 18;

		// hover/press durumuna göre renkler
		Color top, bottom, border;
		if (!isEnabled()) {
			top = new Color(110, 110, 120);
			bottom = new Color(70, 70, 80);
			border = new Color(0, 0, 0, 120);
		} else if (pressed) {
			top = new Color(35, 140, 200);
			bottom = new Color(10, 90, 150);
			border = new Color(0, 0, 0, 170);
		} else if (hover) {
			top = new Color(70, 190, 245);
			bottom = new Color(20, 130, 200);
			border = new Color(0, 0, 0, 170);
		} else {
			top = new Color(60, 170, 235);
			bottom = new Color(20, 120, 190);
			border = new Color(0, 0, 0, 160);
		}

		// hafif gölge
		g2.setColor(new Color(0, 0, 0, 80));
		g2.fillRoundRect(4, 4, w - 4, h - 4, arc, arc);

		// gradient gövde
		GradientPaint gp = new GradientPaint(0, 0, top, 0, h, bottom);
		g2.setPaint(gp);
		int dy = pressed ? 2 : 0;
		g2.fillRoundRect(0, dy, w - 4, h - 4, arc, arc);

		// border
		g2.setColor(border);
		g2.setStroke(new BasicStroke(2f));
		g2.drawRoundRect(0, dy, w - 4, h - 4, arc, arc);

		// text (hafif gölge ile)
		String text = getText();
		FontMetrics fm = g2.getFontMetrics(getFont());
		int tx = (w - fm.stringWidth(text)) / 2 - 2;
		int ty = (h - fm.getHeight()) / 2 + fm.getAscent() - 2 + dy;

		g2.setFont(getFont());
		g2.setColor(new Color(0, 0, 0, 130));
		g2.drawString(text, tx + 2, ty + 2);

		g2.setColor(getForeground());
		g2.drawString(text, tx, ty);

		g2.dispose();
	}
}
