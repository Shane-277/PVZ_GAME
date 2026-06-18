package main;

import java.util.Random;

import jgame.JGColor;
import jgame.JGObject;

public class Pea_Shooter extends JGObject
{
	private int FULL_HEALTH = 100;
	public int hp = FULL_HEALTH;
	private int delay = 0;
	private int aimDelay = 0;
	private int shootDelay = 100;
	private int peaCount = 1;
	private int pendingPeas = 0;
	private int burstPeaCount = 0;
	private int burstPeaIndex = 0;
	private int burstPeaDelay = 0;
	private double damage = 1.0;
	private int playerLevel = 1;
	private int damageUpgradeCount = 0;
	private int attackSpeedUpgradeCount = 0;
	private static final int MAX_DAMAGE_UPGRADES = 15;
	private static final int MAX_ATTACK_SPEED_UPGRADES = 15;
	private static final int TARGET_AIM_DELAY = 25;
	private static final int BURST_PEA_INTERVAL = 5;
	private static final int BAR_WIDTH = 30;
	private static final int BAR_HEIGHT = 9;
	private main game;
	private int gridY;
	private String currentImage = ImageIds.PLANTS_PEASHOOTER_VISUAL;
	private int imageStage = 1;
	private Random random = new Random();

	public Pea_Shooter(main game, double x, double y)
	{
		super(TypeIds.PLANTS_PEASHOOTER, true, x, y, CollisionIds.PLANTS_PEASHOOTER, ImageIds.PLANTS_PEASHOOTER_VISUAL);
		this.game = game;
		this.gridY = (int) Math.round((y - main.GRID_START_Y) / main.GRID_CELL_HEIGHT);
	}

	public void setGridPosition(int gridY, double x, double y)
	{
		this.gridY = gridY;
		this.x = x;
		this.y = y;
		this.delay = 0;
		this.aimDelay = TARGET_AIM_DELAY;
		this.pendingPeas = 0;
		this.burstPeaDelay = 0;
	}

	@Override
	public void paint()
	{
		game.drawImage(x, y + 38, ImageIds.MINECART_VISUAL);
		game.drawImage(x, y, currentImage);
		double pct = ((double) hp) / FULL_HEALTH;
		game.setColor(JGColor.green);
		game.drawRect(x, y - 10, BAR_WIDTH * pct, BAR_HEIGHT, true, false);
		game.setColor(JGColor.white);
		game.drawRect(x, y - 10, BAR_WIDTH, BAR_HEIGHT, false, false);
	}

	@Override
	public void move()
	{
		if (!game.start)
		{
			this.remove();
			return;
		}
		if (!game.hasZombieInRow(gridY))
		{
			delay = 0;
			aimDelay = TARGET_AIM_DELAY;
			pendingPeas = 0;
			burstPeaDelay = 0;
			return;
		}
		if (aimDelay > 0)
		{
			aimDelay--;
			return;
		}
		if (pendingPeas > 0)
		{
			shootBurstPea();
		}
		if (delay <= 0 && pendingPeas == 0)
		{
			startBurst();
			delay = shootDelay;
		}
		else
		{
			delay--;
		}
	}

	private void startBurst()
	{
		pendingPeas = peaCount;
		burstPeaCount = peaCount;
		burstPeaIndex = 0;
		burstPeaDelay = 0;
		shootBurstPea();
	}

	private void shootBurstPea()
	{
		if (burstPeaDelay > 0)
		{
			burstPeaDelay--;
			return;
		}
		double offsetY = (burstPeaIndex - (burstPeaCount - 1) / 2.0) * 10;
		int peaType = getNextPeaType();
		double peaDamage = peaType == Pea.FIRE ? damage * 1.5 : damage;
		new Pea(game, x + 30, y + 20 + offsetY, peaDamage, peaType);
		burstPeaIndex++;
		pendingPeas--;
		burstPeaDelay = BURST_PEA_INTERVAL;
	}

	private int getNextPeaType()
	{
		int specialChance = getSpecialPeaChance();
		if (specialChance == 0 || random.nextInt(100) >= specialChance)
		{
			return Pea.NORMAL;
		}
		return random.nextBoolean() ? Pea.FIRE : Pea.ICE;
	}

	private int getSpecialPeaChance()
	{
		if (playerLevel >= 12)
		{
			return 50;
		}
		if (playerLevel >= 8)
		{
			return 30;
		}
		if (playerLevel >= 4)
		{
			return 10;
		}
		return 0;
	}

	public boolean increaseDamage()
	{
		if (isDamageMaxed())
		{
			return false;
		}
		damage += 0.5;
		damageUpgradeCount++;
		return true;
	}

	public boolean increaseAttackSpeed()
	{
		if (isAttackSpeedMaxed())
		{
			return false;
		}
		shootDelay = Math.max(40, shootDelay - 5);
		attackSpeedUpgradeCount++;
		return true;
	}

	public void updatePeaCountForLevel(int level)
	{
		playerLevel = level;
		updateImageForLevel(level);
		if (level >= 12)
		{
			peaCount = 4;
		}
		else if (level >= 8)
		{
			peaCount = 3;
		}
		else if (level >= 4)
		{
			peaCount = 2;
		}
		else
		{
			peaCount = 1;
		}
	}

	private void updateImageForLevel(int level)
	{
		int nextStage = getImageStageForLevel(level);
		if (nextStage == imageStage)
		{
			return;
		}
		imageStage = nextStage;
		pendingPeas = 0;
		burstPeaDelay = 0;
		currentImage = getImageForStage(imageStage);
	}

	private int getImageStageForLevel(int level)
	{
		if (level >= 8)
		{
			return 3;
		}
		if (level >= 4)
		{
			return 2;
		}
		return 1;
	}

	private String getImageForStage(int stage)
	{
		if (stage == 3)
		{
			return ImageIds.PLANTS_PEASHOOTER_LV3_VISUAL;
		}
		if (stage == 2)
		{
			return ImageIds.PLANTS_PEASHOOTER_LV2_VISUAL;
		}
		return ImageIds.PLANTS_PEASHOOTER_VISUAL;
	}

	public double getDamage()
	{
		return damage;
	}

	public int getShootDelay()
	{
		return shootDelay;
	}

	public int getPeaCount()
	{
		return peaCount;
	}

	public boolean isDamageMaxed()
	{
		return damageUpgradeCount >= MAX_DAMAGE_UPGRADES;
	}

	public boolean isAttackSpeedMaxed()
	{
		return attackSpeedUpgradeCount >= MAX_ATTACK_SPEED_UPGRADES;
	}

	public int getDamageUpgradeCount()
	{
		return damageUpgradeCount;
	}

	public int getMaxDamageUpgrades()
	{
		return MAX_DAMAGE_UPGRADES;
	}

	public int getAttackSpeedUpgradeCount()
	{
		return attackSpeedUpgradeCount;
	}

	public int getMaxAttackSpeedUpgrades()
	{
		return MAX_ATTACK_SPEED_UPGRADES;
	}

	@Override
	public void remove()
	{
		game.onPeaShooterRemoved(this);
		super.remove();
	}
}
