package termProject;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

class GameState {

	final int ts;
	int money = 0;
	int score = 0;
	int kills = 0;

	MapData currentMap = MapData.MAP_1; // default

	int baseHp = 100; // yüzde
	int leaks = 0;
	boolean gameWin = false;
	boolean gameOver = false;

	int[][] map;
	int pathTileId = 93;

	final List<Point2D.Double> path = new ArrayList<>();

	final List<EnemyBase> enemies = new ArrayList<>();
	final List<Projectile> projectiles = new ArrayList<>();
	final List<TowerShot> towerShots = new ArrayList<>();
	final List<Tower> towers = new ArrayList<>();

	final List<Wave> waves = new ArrayList<>();
	int currentWave = 0;
	double spawnTimer = 0;

	GameState(int ts) {
		this.ts = ts;
	}

	void setMap(MapData map) {
		this.currentMap = map;
		this.map = map.tiles;

		if (map == MapData.MAP_1) {
			pathTileId = 93;
		} else {
			pathTileId = 34;
		}

		rebuildPath();
	}


	void resetForNewGame() {
		baseHp = 100;
		leaks = 0;
		gameWin = false;
		gameOver = false;
		kills = 0;

		enemies.clear();
		projectiles.clear();
		towerShots.clear();
		towers.clear();

		waves.clear();
		WaveSystem.buildDefaultWaves(waves);

		currentWave = 0;
		spawnTimer = 0;

		money = 400;
		score = 0;

		rebuildPath();
	}

	void rebuildPath() {
		path.clear();
		if (map == null) {
			return;
		}
		path.addAll(PathBuilder.buildPathFromMap(map, ts, pathTileId));
	}

	void tick(double dt) {

		if (gameOver || gameWin) {
			return;
		}


		// ===== WAVE SPAWN =====
		if (currentWave < waves.size() && !path.isEmpty()) {
			Wave w = waves.get(currentWave);

			spawnTimer -= dt;
			if (spawnTimer <= 0 && !w.isEmpty()) {
				Point2D.Double p = path.get(0);
				Spawn s = w.next();

				if (s.isTank()) {
					enemies.add(new TankEnemy(this, s.tank, p.x, p.y));
					spawnTimer = 3.0;
				} else {
					enemies.add(new SoldierEnemy(this, s.soldier, p.x, p.y));
					spawnTimer = 0.6;
				}
			}

			if (w.isEmpty() && enemies.isEmpty()) {
				currentWave++;
				if (currentWave >= waves.size()) {
					gameWin = true; // ✅ WIN
					return;
				}
			}
		}

		// 1) enemies hareket/update
		for (EnemyBase e : enemies) {
			e.update(dt);
		}

		// 2) tank projectile update
		for (Projectile p : projectiles) {
			p.update(dt);
		}
		projectiles.removeIf(p -> !p.alive);

		// 3) towers update
		for (Tower t : towers) {
			t.update(this, dt);
		}
		towers.removeIf(t -> !t.alive);

		// 4) tower shots update (enemy burada ölüyor)
		for (TowerShot s : towerShots) {
			s.update(dt);
		}
		towerShots.removeIf(s -> !s.alive);

		// 5) EN SON: ödül + enemy sil
		for (EnemyBase e : enemies) {
			if (!e.alive && e.killed) {
				money += e.rewardMoney;
				score += e.rewardScore;
				kills++;
				e.killed = false; // ödül 1 kere yazılsın
			}
		}
		enemies.removeIf(e -> !e.alive);

		if (gameOver) {
			return;
		}
	}


	void placeTower(int tx, int ty, TowerType type) {
		if (type == null) {
			return;
		}
		if (map == null) {
			return;
		}

		// sınır kontrol
		if (tx < 0 || ty < 0 || ty >= map.length || tx >= map[0].length) {
			return;
		}

		// yola tower koyma
		if (map[ty][tx] == pathTileId) {
			return;
		}

		// aynı tile'a ikinci tower koyma
		for (Tower t : towers) {
			if (t.tileX == tx && t.tileY == ty) {
				return;
			}

		}

		if (money < type.cost) {
			return;
		}

		money -= type.cost;

		towers.add(new Tower(tx, ty, type));
	}

	// ===== helpers used by enemies/towers/projectiles =====

	double towerCenterX(Tower t) {
		return t.tileX * ts + ts / 2.0;
	}

	double towerCenterY(Tower t) {
		return t.tileY * ts + ts / 2.0;
	}

	double dist2(double x1, double y1, double x2, double y2) {
		double dx = x2 - x1;
		double dy = y2 - y1;
		return dx * dx + dy * dy;
	}

	Tower findNearestTowerInRange(double ex, double ey, double range) {
		Tower best = null;
		double bestD = range * range;

		for (Tower t : towers) {
			double dx = towerCenterX(t) - ex;
			double dy = towerCenterY(t) - ey;
			double d = dx * dx + dy * dy;
			if (d < bestD) {
				bestD = d;
				best = t;
			}
		}
		return best;
	}

	EnemyBase findNearestEnemyInRange(double x, double y, double range) {
		EnemyBase best = null;
		double bestD = range * range;

		for (EnemyBase e : enemies) {
			if (!e.alive) {
				continue;
			}
			double dx = e.x - x;
			double dy = e.y - y;
			double d = dx * dx + dy * dy;
			if (d < bestD) {
				bestD = d;
				best = e;
			}
		}
		return best;
	}

	void sellTowerAt(int tx, int ty) {
		Tower found = null;

		for (Tower t : towers) {
			if (t.tileX == tx && t.tileY == ty) {
				found = t;
				break;
			}
		}

		if (found == null) {
			return;
		}

		// İADE ( %50)
		int refund = (int) Math.round(found.type.cost * 0.50);
		money += refund;

		towers.remove(found);
	}

	void onLeak() {
		leaks++;
		baseHp -= 10;

		if (leaks >= 10 || baseHp <= 0) {
			baseHp = Math.max(baseHp, 0);
			gameOver = true;
		}
	}

}
