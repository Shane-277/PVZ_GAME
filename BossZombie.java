package game;

import jgame.JGColor;
import jgame.JGObject;

public class BossZombie extends JGObject
{
	private static final double FULL_HP = 1800;
	private static final int THIRD_ROW = 2;
	private static final int ATTACK_INTERVAL = 900;
	private static final int RAGE_ATTACK_INTERVAL = 480;
	private static final int WARNING_TIME = 120;
	private static final int RESPAWN_DELAY = 60;
	private static final double WALK_SPEED = -0.08;
	private static final double CHARGE_SPEED = -6.0;
	private static final double RAGE_SPEED_MULTIPLIER = 1.5;
	private static final double ICE_SLOW_MULTIPLIER = 0.7;
	private static final int ICE_SLOW_TIME = 300;
	private static final double RESET_X = main.SCREEN_WIDTH + 40;
	private static final double OFFSCREEN_LEFT = -90;
	private static final double HOLD_X = main.GRID_START_X + 6 * main.GRID_CELL_WIDTH;
	private static final int BAR_WIDTH = 75;
	private static final int BAR_HEIGHT = 8;

	private double hp = FULL_HP;
	private main game;
	private boolean killCounted = false;
	private boolean rowCounted = true;
	private int row;
	private int attackTimer = ATTACK_INTERVAL;
	private int warningTimer = 0;
	private boolean warning = false;
	private boolean movingToTargetRow = false;
	private boolean charging = false;
	private boolean waitingToRespawn = false;
	private int slowTimer = 0;
	private int respawnTimer = 0;
	private double warningX = 0;
	private double targetY = 0;
	private double chargeStartHp = FULL_HP;

	public BossZombie(main game, double x, double y, int row)
	{
		super(TypeIds.ZOMBIES, true, x, y, CollisionIds.ZOMBIES, ImageIds.BOSS_VISUAL);
		this.game = game;
		this.row = row;
		this.game.addZombieToRow(row);
		this.xspeed = getWalkSpeed();
	}

	@Override
	public void move()
	{
		if (!game.start)
		{
			remove();
			return;
		}
		updateSlowTimer();
		if (waitingToRespawn)
		{
			xspeed = 0;
			respawnTimer--;
			if (respawnTimer <= 0)
			{
				startReentering();
			}
			return;
		}
		if (charging)
		{
			xspeed = getChargeSpeed();
			if (x <= OFFSCREEN_LEFT)
			{
				startRespawnDelay();
			}
			return;
		}
		if (movingToTargetRow)
		{
			xspeed = 0;
			double dy = targetY - y;
			double verticalSpeed = getVerticalSpeed();
			if (Math.abs(dy) <= verticalSpeed)
			{
				y = targetY;
				movingToTargetRow = false;
				startWarning();
			}
			else
			{
				y += Math.signum(dy) * verticalSpeed;
			}
			return;
		}
		if (warning)
		{
			xspeed = 0;
			warningTimer--;
			x = warningX + (warningTimer % 8 < 4 ? -2 : 2);
			if (warningTimer <= 0)
			{
				x = warningX;
				warning = false;
				chargeStartHp = hp;
				charging = true;
			}
			return;
		}
		if (x > HOLD_X)
		{
			xspeed = getWalkSpeed();
			if (x + xspeed <= HOLD_X)
			{
				x = HOLD_X;
				xspeed = 0;
			}
			return;
		}
		x = HOLD_X;
		xspeed = 0;
		attackTimer--;
		if (attackTimer <= 0)
		{
			startMovingToPlayerRow();
		}
	}

	@Override
	public void hit(JGObject obj)
	{
		if (obj instanceof Pea_Shooter ps)
		{
			ps.remove();
		}
		if (obj instanceof Pea p)
		{
			p.remove();
			if (charging || waitingToRespawn)
			{
				return;
			}
			hp -= p.getDamage();
			updateRageAttackTimer();
			if (p.isIcePea())
			{
				slowTimer = ICE_SLOW_TIME;
			}
			if (hp <= 0)
			{
				countKill();
				remove();
			}
		}
	}

	@Override
	public void paint()
	{
		double pct = hp / FULL_HP;
		game.setColor(slowTimer > 0 ? JGColor.cyan : getBossHealthColor());
		game.drawRect(x, y - 14, BAR_WIDTH * pct, BAR_HEIGHT, true, false);
		game.setColor(JGColor.white);
		game.drawRect(x, y - 14, BAR_WIDTH, BAR_HEIGHT, false, false);
	}

	private void startMovingToPlayerRow()
	{
		int targetRow = game.getPlayerRow();
		updateRow(targetRow);
		targetY = main.GRID_START_Y + targetRow * main.GRID_CELL_HEIGHT;
		movingToTargetRow = true;
	}

	private void startWarning()
	{
		warningX = x;
		warningTimer = WARNING_TIME;
		warning = true;
	}

	private void startRespawnDelay()
	{
		charging = false;
		waitingToRespawn = true;
		respawnTimer = RESPAWN_DELAY;
		hp = chargeStartHp;
		if (rowCounted)
		{
			rowCounted = false;
			game.removeZombieFromRow(row);
		}
		x = RESET_X;
		y = main.GRID_START_Y + THIRD_ROW * main.GRID_CELL_HEIGHT;
		xspeed = 0;
	}

	private void startReentering()
	{
		waitingToRespawn = false;
		x = RESET_X;
		y = main.GRID_START_Y + THIRD_ROW * main.GRID_CELL_HEIGHT;
		updateRow(THIRD_ROW);
		xspeed = getWalkSpeed();
		attackTimer = getAttackInterval();
		movingToTargetRow = false;
		warning = false;
		charging = false;
	}

	private void updateRow(int newRow)
	{
		if (newRow == row)
		{
			if (!rowCounted)
			{
				rowCounted = true;
				game.addZombieToRow(row);
			}
			return;
		}
		if (rowCounted)
		{
			game.removeZombieFromRow(row);
		}
		row = newRow;
		rowCounted = true;
		game.addZombieToRow(row);
	}

	private void countKill()
	{
		if (!killCounted)
		{
			killCounted = true;
			game.recordZombieKill(main.BOSS_ZOMBIE_SCORE);
			game.winGame();
		}
	}

	private double getWalkSpeed()
	{
		return applySpeedModifiers(WALK_SPEED);
	}

	private double getChargeSpeed()
	{
		return applySpeedModifiers(CHARGE_SPEED);
	}

	private double getVerticalSpeed()
	{
		return Math.abs(applySpeedModifiers(4));
	}

	private double applySpeedModifiers(double speed)
	{
		double result = isRaging() ? speed * RAGE_SPEED_MULTIPLIER : speed;
		return slowTimer > 0 ? result * ICE_SLOW_MULTIPLIER : result;
	}

	private int getAttackInterval()
	{
		return isRaging() ? RAGE_ATTACK_INTERVAL : ATTACK_INTERVAL;
	}

	private void updateRageAttackTimer()
	{
		if (isRaging() && attackTimer > RAGE_ATTACK_INTERVAL)
		{
			attackTimer = RAGE_ATTACK_INTERVAL;
		}
	}

	public boolean isRaging()
	{
		return hp < FULL_HP / 2;
	}

	private JGColor getBossHealthColor()
	{
		return isRaging() ? JGColor.orange : JGColor.red;
	}

	private void updateSlowTimer()
	{
		if (slowTimer > 0)
		{
			slowTimer--;
		}
	}

	@Override
	public void remove()
	{
		if (rowCounted)
		{
			rowCounted = false;
			game.removeZombieFromRow(row);
		}
		super.remove();
	}
}
