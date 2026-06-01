package termProject;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Instant;

public class ScoreService {

	public static class HighScoreEntry {
		public final String username;
		public final int score;
		public final Instant time;

		public HighScoreEntry(String username, int score, Instant time) {
			this.username = username;
			this.score = score;
			this.time = time;
		}
	}

	private static final Path SCORES = Paths.get("scores.csv");

	private static String normUser(String username) {
		if (username == null || username.isBlank()) {
			return "guest";
		}
		return username.trim();
	}

	public static void recordScore(String username, MapData map, int score, int kills) {
		try {
			username = normUser(username);
			String line = username + "," + map.name() + "," + score + "," + kills + "," + Instant.now().toString()
					+ System.lineSeparator();
			Files.writeString(SCORES, line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	// GLOBAL (tüm kullanıcılar) - map bazlı best entry
	public static HighScoreEntry getBestEntry(MapData map) {
		if (!Files.exists(SCORES)) {
			return null;
		}

		HighScoreEntry best = null;
		try {
			for (String line : Files.readAllLines(SCORES)) {
				String[] p = line.split(",");
				if (p.length < 5) {
					continue;
				}

				String mapName = p[1].trim();
				if (!mapName.equals(map.name())) {
					continue;
				}

				String user = p[0].trim();
				int score = Integer.parseInt(p[2].trim());
				Instant time = Instant.parse(p[4].trim());

				if (best == null || score > best.score) {
					best = new HighScoreEntry(user, score, time);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return best;
	}

	// USER + MAP bazlı best entry
	public static HighScoreEntry getBestEntryForUser(String username, MapData map) {
		username = normUser(username);
		if (!Files.exists(SCORES)) {
			return null;
		}

		HighScoreEntry best = null;
		try {
			for (String line : Files.readAllLines(SCORES)) {
				String[] p = line.split(",");
				if (p.length < 5) {
					continue;
				}

				String u = p[0].trim();
				String mapName = p[1].trim();

				if (!u.equals(username)) {
					continue; // sadece bu user
				}
				if (!mapName.equals(map.name()))
				 {
						continue; // sadece bu map
				}

				int score = Integer.parseInt(p[2].trim());
				Instant time = Instant.parse(p[4].trim());

				if (best == null || score > best.score) {
					best = new HighScoreEntry(u, score, time);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return best;
	}

	// USER + MAP bazlı highscore (sadece sayı)
	public static int getHighscoreForUser(String username, MapData map) {
		HighScoreEntry e = getBestEntryForUser(username, map);
		return (e == null) ? 0 : e.score;
	}

	// GLOBAL highscore (tüm kullanıcılar) - map bazlı (sadece sayı)
	public static int getHighscore(MapData map) {
		HighScoreEntry e = getBestEntry(map);
		return (e == null) ? 0 : e.score;
	}
}
