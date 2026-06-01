package termProject;

import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;

enum TowerType {
	// topAsset, projectileAsset, range, cooldown, projectileSpeed, damage, cost
	TOWER_1(249, 297, 260, 0.70, 420, 25, 100), TOWER_2(250, 297, 320, 0.90, 430, 35, 250),
	TOWER_3(226, 251, 360, 1.20, 500, 80, 500), TOWER_4(227, 252, 420, 1.50, 520, 140, 800);

	final int topAsset;
	final int projectileAsset;
	final double range;
	final double cooldown;
	final double projectileSpeed;
	final double damage;
	final int cost; // ✅

	TowerType(int topAsset, int projectileAsset, double range, double cooldown, double projectileSpeed, double damage,
			int cost) {
		this.topAsset = topAsset;
		this.projectileAsset = projectileAsset;
		this.range = range;
		this.cooldown = cooldown;
		this.projectileSpeed = projectileSpeed;
		this.damage = damage;
		this.cost = cost;
	}
}



class Tower {
	final int tileX, tileY;
	final TowerType type;

	boolean alive = true;
	double hp = 200; // başlangıç canı
	double maxHp = 200;

	double cd = 0;
	double angle = -Math.PI / 2; // başlangıç yukarı
	EnemyBase lockedTarget = null;

	Tower(int x, int y, TowerType type) {
		this.tileX = x;
		this.tileY = y;
		this.type = type;
	}

	void update(GameState state, double dt) {
		double cx = state.towerCenterX(this);
		double cy = state.towerCenterY(this);

		// kilitli hedefi kontrol
		if (lockedTarget != null) {
			if (!lockedTarget.alive || state.dist2(cx, cy, lockedTarget.x, lockedTarget.y) > type.range * type.range) {
				lockedTarget = null;
			}
		}

		// hedef yoksa en yakını seç
		if (lockedTarget == null) {
			lockedTarget = state.findNearestEnemyInRange(cx, cy, type.range);
		}

		if (lockedTarget == null) {
			return;
		}

		// hedefe dön
		angle = Math.atan2(lockedTarget.y - cy, lockedTarget.x - cx) + Math.PI;

		// cooldown
		cd -= dt;
		if (cd > 0) {
			return;
		}
		cd = type.cooldown;

		// ateş et
		state.towerShots
				.add(new TowerShot(cx, cy, lockedTarget, type.projectileSpeed, type.projectileAsset, type.damage));

	}

	void takeDamage(double dmg) {
		if (!alive) {
			return;
		}
		hp -= dmg;
		if (hp <= 0) {
			alive = false;
		}
	}

}

class TowerShot {
	double x, y;
	double vx, vy;
	boolean alive = true;
	double angle = 0;
	final double damage;

	EnemyBase target;
	final double speed;
	final int assetIdx;

	TowerShot(double x, double y, EnemyBase target, double speed, int assetIdx, double damage) {
		this.x = x;
		this.y = y;
		this.target = target;
		this.speed = speed;
		this.assetIdx = assetIdx;
		this.damage = damage;
		recalcVelocity();

	}

	void recalcVelocity() {
		if (target == null || !target.alive) {
			alive = false;
			return;
		}
		double dx = target.x - x;
		double dy = target.y - y;
		double d = Math.hypot(dx, dy);
		if (d < 1e-6) {
			alive = false;
			return;
		}
		vx = (dx / d) * speed;
		vy = (dy / d) * speed;
	}

	void update(double dt) {
		if (!alive) {
			return;
		}
		if (target == null || !target.alive) {
			alive = false;
			return;
		}

		if (Math.hypot(target.x - x, target.y - y) < 14) {
			target.takeDamage(damage);
			alive = false;
			return;
		}

		recalcVelocity();
		x += vx * dt;
		y += vy * dt;
		double offset = (assetIdx == 297) ? (-Math.PI / 2) : (+Math.PI / 2);
		angle = Math.atan2(vy, vx) + offset;



	}



	void draw(Graphics2D g2) {
		int s = 40;

		AffineTransform old = g2.getTransform();

		g2.translate(x, y);
		g2.rotate(angle);
		g2.translate(-s / 2.0, -s / 2.0);

		g2.drawImage(AssetManager.get(assetIdx, s, s), 0, 0, null);

		g2.setTransform(old);
	}


}
