package termProject;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.GlyphVector;

import javax.swing.JLabel;

public class OutlinedLabel extends JLabel {

	public OutlinedLabel(String text) {
		super(text);
		setOpaque(false);
		setForeground(Color.WHITE);
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		Font font = getFont();
		String text = getText();

		FontMetrics fm = g2.getFontMetrics(font);
		int x = (getWidth() - fm.stringWidth(text)) / 2;
		int y = fm.getAscent();

		GlyphVector gv = font.createGlyphVector(g2.getFontRenderContext(), text);
		Shape shape = gv.getOutline(x, y);

		// shadow
		g2.setColor(new Color(0, 0, 0, 150));
		g2.translate(3, 3);
		g2.fill(shape);
		g2.translate(-3, -3);

		// outline
		g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g2.setColor(Color.BLACK);
		g2.draw(shape);

		// fill
		g2.setColor(getForeground());
		g2.fill(shape);

		g2.dispose();
	}
}
