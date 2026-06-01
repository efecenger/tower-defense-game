package termProject;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

class Spawn {
	final EnemyType soldier; // null olabilir
	final TankType tank; // null olabilir

	Spawn(EnemyType soldier, TankType tank) {
		this.soldier = soldier;
		this.tank = tank;
	}

	boolean isTank() {
		return tank != null;
	}
}

class Wave {
	final List<Spawn> queue = new ArrayList<>();

	Wave addSoldier(EnemyType type, int count) {
		for (int i = 0; i < count; i++) {
			queue.add(new Spawn(type, null));
		}
		return this;
	}

	Wave addTank(TankType type, int count) {
		for (int i = 0; i < count; i++) {
			queue.add(new Spawn(null, type));
		}
		return this;
	}

	boolean isEmpty() {
		return queue.isEmpty();
	}

	Spawn next() {
		return queue.remove(0);
	}
}

class WaveSystem {
	static void buildDefaultWaves(List<Wave> waves) {
		// 1) 10 (sadece 245)
		waves.add(new Wave().addSoldier(EnemyType.SOLDIER_245, 10));

		// 2) 20 (sadece 245)
		waves.add(new Wave().addSoldier(EnemyType.SOLDIER_245, 20));

		// 3) 30 (5 tane 248 + 25 tane 245)
		waves.add(new Wave().addSoldier(EnemyType.SOLDIER_248, 5).addSoldier(EnemyType.SOLDIER_245, 25));

		// 4) 40 (15 tane 248 + 25 tane 245)
		waves.add(new Wave().addSoldier(EnemyType.SOLDIER_248, 15).addSoldier(EnemyType.SOLDIER_245, 25));

		// 5) 50 (25 tane 248 + 25 tane 245)
		waves.add(new Wave().addSoldier(EnemyType.SOLDIER_248, 25).addSoldier(EnemyType.SOLDIER_245, 25));

		// 6) 60 = 10 tankA + 50 asker (hepsi 248)
		waves.add(new Wave().addTank(TankType.TANK_A, 10).addSoldier(EnemyType.SOLDIER_248, 50));

		// 7) 70 = 20 tankA + 50 asker (5 tane 246 + 45 tane 248)
		waves.add(new Wave().addTank(TankType.TANK_A, 20).addSoldier(EnemyType.SOLDIER_246, 5)
				.addSoldier(EnemyType.SOLDIER_248, 45));

		// 8) 80 = 30 tank (15 A + 15 B) + 50 asker (20 tane 246 + 30 tane 248)
		waves.add(new Wave().addTank(TankType.TANK_A, 15).addTank(TankType.TANK_B, 15)
				.addSoldier(EnemyType.SOLDIER_246, 20).addSoldier(EnemyType.SOLDIER_248, 30));

		// 9) 90 = 40 tankB + 50 asker (25 tane 246 + 25 tane 248)
		waves.add(new Wave().addTank(TankType.TANK_B, 40).addSoldier(EnemyType.SOLDIER_246, 25)
				.addSoldier(EnemyType.SOLDIER_248, 25));

		// 10) 100 = 50 tankB + 50 asker (hepsi 246)
		waves.add(new Wave().addTank(TankType.TANK_B, 50).addSoldier(EnemyType.SOLDIER_246, 50));
	}
}

class PathBuilder {

	static List<Point2D.Double> buildPathFromMap(int[][] map, int ts, int pathTileId) {
		List<Point2D.Double> path = new ArrayList<>();
		if (map == null) {
			return path;
		}

		int rows = map.length;
		int cols = map[0].length;

		boolean[][] isPath = new boolean[rows][cols];
		for (int r = 0; r < rows; r++) {
			for (int c = 0; c < cols; c++) {
				isPath[r][c] = (map[r][c] == pathTileId);
			}
		}

		// başlangıç: komşusu 1 olan tile (uç)
		int sr = -1, sc = -1;
		outer: for (int r = 0; r < rows; r++) {
			for (int c = 0; c < cols; c++) {
				if (!isPath[r][c]) {
					continue;
				}
				int deg = 0;
				if (r > 0 && isPath[r - 1][c]) {
					deg++;
				}
				if (r < rows - 1 && isPath[r + 1][c]) {
					deg++;
				}
				if (c > 0 && isPath[r][c - 1]) {
					deg++;
				}
				if (c < cols - 1 && isPath[r][c + 1]) {
					deg++;
				}
				if (deg == 1) {
					sr = r;
					sc = c;
					break outer;
				}
			}
		}

		if (sr == -1) {
			return path;
		}

		int pr = -1, pc = -1;
		int cr = sr, cc = sc;

		while (true) {
			path.add(new Point2D.Double(cc * ts + ts / 2.0, cr * ts + ts / 2.0));

			int nr = -1, nc = -1;
			int[][] d = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };

			for (int[] v : d) {
				int rr = cr + v[0], cc2 = cc + v[1];
				if (rr < 0 || cc2 < 0 || rr >= rows || cc2 >= cols) {
					continue;
				}
				if (!isPath[rr][cc2]) {
					continue;
				}
				if (rr == pr && cc2 == pc) {
					continue;
				}

				nr = rr;
				nc = cc2;
				break;
			}

			if (nr == -1) {
				break;
			}
			pr = cr;
			pc = cc;
			cr = nr;
			cc = nc;
		}

		return path;
	}
}
