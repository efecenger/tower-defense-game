package termProject;

import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;

abstract class EnemyBase {
	double x, y;
	int wp = 0;
	boolean alive = true;

	double bodyAngle = 0;


	double hp;
	double maxHp;

	boolean killed = false;

	int rewardMoney = 0;
	int rewardScore = 0;

	void die(boolean killedByPlayer) {
		alive = false;
		killed = killedByPlayer;
	}

	void initHp(double maxHp) {
		this.maxHp = maxHp;
		this.hp = maxHp;
	}

	void takeDamage(double dmg) {
		if (!alive) {
			return;
		}
		hp -= dmg;
		if (hp <= 0) {
			die(true);
		}
	}

	abstract void update(double dt);

	abstract void draw(Graphics2D g2);
}


enum EnemyType {
	SOLDIER_245(245, 120, 80, 25, 10), // ✅ en az
	SOLDIER_248(248, 160, 150, 40, 18), // ✅ orta
	SOLDIER_246(246, 140, 110, 60, 28); // ✅ en çok

	final int spriteIndex;
	final double speed;
	final double hp;
	final int money;
	final int score;

	EnemyType(int spriteIndex, double speed, double hp, int money, int score) {
		this.spriteIndex = spriteIndex;
		this.speed = speed;
		this.hp = hp;
		this.money = money;
		this.score = score;
	}
}



class SoldierEnemy extends EnemyBase {
	private final GameState state;
	private final EnemyType type;

	SoldierEnemy(GameState state, EnemyType type, double x, double y) {
		this.state = state;
		this.type = type;
		this.x = x;
		this.y = y;
		initHp(type.hp); // ✅

		this.rewardMoney = type.money;
		this.rewardScore = type.score;

	}


	@Override
	void update(double dt) {
		if (!alive || state.path.isEmpty() || wp >= state.path.size()) {
			return;
		}

		Point2D.Double t = state.path.get(wp);
		double dx = t.x - x;
		double dy = t.y - y;
		double d = Math.hypot(dx, dy);

		bodyAngle = Math.atan2(dy, dx);

		double step = type.speed * dt;
		if (d <= step) {
			x = t.x;
			y = t.y;
			wp++;
			if (wp >= state.path.size()) {
				die(false);
				state.onLeak(); // base can düşür, sayaç arttır
				return;
			}
		} else {
			x += (dx / d) * step;
			y += (dy / d) * step;
		}
	}

	@Override
	void draw(Graphics2D g2) {
		int s = 48;
		var img = AssetManager.get(type.spriteIndex, s, s);

		AffineTransform old = g2.getTransform();
		g2.translate(x, y);
		g2.rotate(bodyAngle);
		g2.translate(-s / 2.0, -s / 2.0);
		g2.drawImage(img, 0, 0, null);
		g2.setTransform(old);
	}
}

enum TankType {
	TANK_A(268, 291, 80, 260, 1.4, 500, 30, 160, 75), TANK_B(269, 292, 65, 320, 1.1, 800, 45, 260, 120);

	final int bodyIdx, turretIdx;
	final double speed, range, cooldown;
	final double hp, damage;
	final int money, score;

	TankType(int bodyIdx, int turretIdx, double speed, double range, double cooldown, double hp, double damage,
			int money, int score) {
		this.bodyIdx = bodyIdx;
		this.turretIdx = turretIdx;
		this.speed = speed;
		this.range = range;
		this.cooldown = cooldown;
		this.hp = hp;
		this.damage = damage;
		this.money = money;
		this.score = score;
	}
}



class TankEnemy extends EnemyBase {
	private final GameState state;
	private final TankType type;

	double turretAngle = 0;
	double shootCd = 0;
	Tower target;

	TankEnemy(GameState state, TankType type, double x, double y) {
		this.state = state;
		this.type = type;
		this.x = x;
		this.y = y;
		initHp(type.hp); // ✅

		this.rewardMoney = type.money;
		this.rewardScore = type.score;

	}


	@Override
	void update(double dt) {

		if (!alive) {
			return;
		}

		// yürüyüş
		if (wp < state.path.size()) {
			Point2D.Double t = state.path.get(wp);
			double dx = t.x - x;
			double dy = t.y - y;
			double d = Math.hypot(dx, dy);

			bodyAngle = Math.atan2(dy, dx);
			double step = type.speed * dt;

			if (d <= step) {
				x = t.x;
				y = t.y;
				wp++;

				if (wp >= state.path.size()) {
					die(false);
					state.onLeak();
					return;
				}

			} else {
				x += (dx / d) * step;
				y += (dy / d) * step;
			}
		} else {
			alive = false;
			return;
		}


		target = state.findNearestTowerInRange(x, y, type.range);

		// turret dön
		if (target != null) {
			turretAngle = Math.atan2(state.towerCenterY(target) - y, state.towerCenterX(target) - x);
		}

		else {
			// saldırmıyorken yürüdüğü yöne bak
			turretAngle = bodyAngle;
		}

		// ateş
		shootCd -= dt;
		if (target != null && shootCd <= 0) {
			shootCd = type.cooldown;
			shootFireball();
		}
	}

	void shootFireball() {
		double mx = x + Math.cos(turretAngle) * 20;
		double my = y + Math.sin(turretAngle) * 20;
		state.projectiles.add(new Projectile(state, mx, my, target, -Math.PI / 2, type.damage));

	}

	@Override
	void draw(Graphics2D g2) {
		int s = 56;

		AffineTransform old = g2.getTransform();
		g2.translate(x, y);
		g2.rotate(bodyAngle);
		g2.translate(-s / 2.0, -s / 2.0);
		g2.drawImage(AssetManager.get(type.bodyIdx, s, s), 0, 0, null);
		g2.setTransform(old);

		old = g2.getTransform();
		g2.translate(x, y);
		g2.rotate(turretAngle);
		g2.translate(-s / 2.0, -s / 2.0);
		g2.drawImage(AssetManager.get(type.turretIdx, s, s), 0, 0, null);
		g2.setTransform(old);
	}
}

class Projectile {
	private final GameState state;

	double x, y;
	double vx, vy;
	boolean alive = true;
	Tower target;
	final double damage;
	double angle = 0;
	final double angleOffset;

	Projectile(GameState state, double x, double y, Tower target, double angleOffset, double damage) {
		this.state = state;
		this.x = x;
		this.y = y;
		this.target = target;
		this.angleOffset = angleOffset;
		this.damage = damage;
		recalcVelocity();
	}


	void recalcVelocity() {
		double tx = state.towerCenterX(target);
		double ty = state.towerCenterY(target);
		double dx = tx - x;
		double dy = ty - y;
		double d = Math.hypot(dx, dy);
		if (d < 1e-6) {
			alive = false;
			return;
		}
		vx = (dx / d) * 340;
		vy = (dy / d) * 340;

		angle = Math.atan2(vy, vx) + angleOffset;

	}

	void update(double dt) {
		if (!alive) {
			return;
		}

		double tx = state.towerCenterX(target);
		double ty = state.towerCenterY(target);
		if (Math.hypot(tx - x, ty - y) < 12) {
			target.takeDamage(damage);
			alive = false;
			return;
		}

		x += vx * dt;
		y += vy * dt;
	}

	void draw(Graphics2D g2) {
		int s = 24;

		AffineTransform old = g2.getTransform();

		g2.translate(x, y);
		g2.rotate(angle);
		g2.translate(-s / 2.0, -s / 2.0);

		g2.drawImage(AssetManager.get(297, s, s), 0, 0, null);

		g2.setTransform(old);
	}


}
