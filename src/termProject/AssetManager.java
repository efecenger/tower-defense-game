package termProject;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

public class AssetManager {

	private static final Map<String, BufferedImage> cache = new HashMap<>();

	public static BufferedImage get(int index, int w, int h) {
		String key = index + "_" + w + "_" + h;
		BufferedImage cached = cache.get(key);
		if (cached != null) {
			return cached;
		}

		String file = "towerDefense_tile" + String.format("%03d", index) + ".png";
		String path = "/PNG/Default size/" + file;

		try {
			URL url = AssetManager.class.getResource(path);
			if (url == null) {
				throw new RuntimeException("RESOURCE NOT FOUND: " + path
						+ " (Check: resources is on build path, folder name has space, file exists)");
			}

			BufferedImage original = ImageIO.read(url);

			// kesin, senkron scale (asla “bazen siyah” yapmaz)
			BufferedImage scaled = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
			Graphics2D g2 = scaled.createGraphics();
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			g2.drawImage(original.getScaledInstance(w, h, Image.SCALE_SMOOTH), 0, 0, null);
			g2.dispose();

			cache.put(key, scaled);
			return scaled;

		} catch (Exception e) {
			throw new RuntimeException("Failed to load/scale: " + path + " -> " + e.getMessage(), e);
		}
	}
}
