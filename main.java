package game;

import java.util.Random;

import jgame.JGColor;
import jgame.platform.StdGame;

public class main extends StdGame
{
	
	private static final long serialVersionUID = 1L;
	private static final int TILE_SIZE = 10;
	private static final int X_QTY = 100;
	private static final int Y_QTY = 75;
	public static final int SCREEN_WIDTH = TILE_SIZE * X_QTY;
	private static final int SCREEN_HEIGHT = TILE_SIZE * Y_QTY;
	private static final int MAX_PLAYER_LEVEL = 15;
	private static final int MIN_ZOMBIE_SPAWN_DELAY = 200;
	private static final int MAX_ZOMBIE_SPAWN_DELAY = 300;
	private static final int MILESTONE_EFFECT_TIME = 120;
	private static final int BOSS_SPAWN_DELAY = 180;
	private static final int BOMB_SPAWN_DELAY = 420;
	public static final int BASIC_ZOMBIE_SCORE = 200;
	public static final int CONEHEAD_ZOMBIE_SCORE = 500;
	public static final int BUCKET_ZOMBIE_SCORE = 800;
	public static final int BOSS_ZOMBIE_SCORE = 5000;
	private int spawnDelay = MIN_ZOMBIE_SPAWN_DELAY;
	public int gameEndDelay = 1;
	private int spawnTimer = -500;
	private Random random = new Random();
	private Pea_Shooter playerPeaShooter;
	private int playerRow = 2;
	private boolean upWasPressed = false;
	private boolean downWasPressed = false;
	private boolean mouseWasPressed = false;
	private int playerLevel = 1;
	private int totalKills = 0;
	private int score = 0;
	private int killsTowardNextLevel = 0;
	private int levelUpTextTimer = 0;
	private String levelUpText = "";
	private int milestoneEffectTimer = 0;
	private int milestoneEffectLevel = 0;
	private int bossSpawnTimer = 0;
	private boolean bossSpawned = false;
	private BossZombie bossZombie;
	private int bombSpawnTimer = 0;
	private boolean playerWon = false;
	public boolean start = false;

	public static final int GRID_START_X = 119;
	public static final int GRID_START_Y = 219;
	public static final int GRID_CELL_WIDTH = 84;
	public static final int GRID_CELL_HEIGHT = 100;
	public static final int GRID_ROWS = 5;
	private int[] zombiesInRow = new int[GRID_ROWS];

	public static void main(String[] args)
	{
		new main();
	}

	public main()
	{
		initEngine(SCREEN_WIDTH, SCREEN_HEIGHT);
	}

	@Override
	public void initCanvas()
	{
		setCanvasSettings(X_QTY, Y_QTY, TILE_SIZE, TILE_SIZE, null, null, null);
	}

	@Override
	public void initGame()
	{
		defineImage(ImageIds.PLANTS_PEASHOOTER_VISUAL, ImageIds.PLANTS_PEASHOOTER_VISUAL,
				CollisionIds.PLANTS_PEASHOOTER, ImageIds.PLANTS_PEASHOOTER_FILE, "-");
		defineImage(ImageIds.PLANTS_PEASHOOTER_LV2_VISUAL, ImageIds.PLANTS_PEASHOOTER_LV2_VISUAL,
				CollisionIds.PLANTS_PEASHOOTER, ImageIds.PLANTS_PEASHOOTER_LV2_FILE, "-");
		defineImage(ImageIds.PLANTS_PEASHOOTER_LV3_VISUAL, ImageIds.PLANTS_PEASHOOTER_LV3_VISUAL,
				CollisionIds.PLANTS_PEASHOOTER, ImageIds.PLANTS_PEASHOOTER_LV3_FILE, "-");
		defineImage("back", "back", 0, "battleBackground.png", "-");
		defineImage(ImageIds.PEA_VISUAL, ImageIds.PEA_VISUAL, CollisionIds.PEA, ImageIds.PEA_FILE, "-");
		defineImage(ImageIds.FIRE_PEA_VISUAL, ImageIds.FIRE_PEA_VISUAL, CollisionIds.PEA, ImageIds.FIRE_PEA_FILE, "-");
		defineImage(ImageIds.ICE_PEA_VISUAL, ImageIds.ICE_PEA_VISUAL, CollisionIds.PEA, ImageIds.ICE_PEA_FILE, "-");
		defineImage(ImageIds.MINECART_VISUAL, ImageIds.MINECART_VISUAL, 0, ImageIds.MINECART_FILE, "-");
		defineImage(ImageIds.BOMB_VISUAL, ImageIds.BOMB_VISUAL, 0, ImageIds.BOMB_FILE, "-");
		defineImage(ImageIds.EXPLODE_VISUAL, ImageIds.EXPLODE_VISUAL, 0, ImageIds.EXPLODE_FILE, "-");
		defineImage("pvbg", "pvbg", 0, "loadingBackground.png", "-");
		defineImage(ImageIds.ZOMBIES_VISUAL, ImageIds.ZOMBIES_VISUAL, CollisionIds.ZOMBIES, ImageIds.ZOMBIES_FILE, "-");
		setBGImage("pvbg");
		defineImage(ImageIds.CONE_VISUAL, ImageIds.CONE_VISUAL, CollisionIds.ZOMBIES, ImageIds.CONE_FILE, "-");
		defineImage(ImageIds.BUCKET_VISUAL, ImageIds.BUCKET_VISUAL, CollisionIds.ZOMBIES, ImageIds.BUCKET_FILE, "-");
		defineImage(ImageIds.BOSS_VISUAL, ImageIds.BOSS_VISUAL, CollisionIds.ZOMBIES, ImageIds.BOSS_FILE, "-");
	}

	@Override
	public void startGame()
	{
		super.startGame();
		for (int i = 0; i < GRID_ROWS; i++)
		{
			zombiesInRow[i] = 0;
		}
		playerRow = GRID_ROWS / 2;
		playerPeaShooter = new Pea_Shooter(this, GRID_START_X, getPlayerY());

		setBGImage("back");
		gameEndDelay = 1;
		spawnTimer = 0;
		upWasPressed = false;
		downWasPressed = false;
		mouseWasPressed = false;
		playerLevel = 1;
		totalKills = 0;
		score = 0;
		killsTowardNextLevel = 0;
		levelUpTextTimer = 0;
		levelUpText = "";
		milestoneEffectTimer = 0;
		milestoneEffectLevel = 0;
		bossSpawnTimer = 0;
		bossSpawned = false;
		bossZombie = null;
		bombSpawnTimer = 0;
		playerWon = false;
		start = true;
		spawnDelay = getNormalSpawnDelay();
	}

	@Override
	public void paintFrame()
	{
		if (gameEndDelay <= 0)
		{
			setBGImage("pvbg");
			if (playerWon)
			{
				setColor(JGColor.green);
				setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 80));
				drawString("YOU WIN!", SCREEN_WIDTH / 2, SCREEN_HEIGHT / 2, 0);
				setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 26));
				drawString("Boss Zombie defeated", SCREEN_WIDTH / 2, SCREEN_HEIGHT / 2 + 70, 0);
			}
			else
			{
				gameOver();
			}
			return;
		}
		if (start)
		{
			drawMilestoneEffect();
			drawPlayerStats();
			drawGameplayText();
			if (levelUpTextTimer > 0)
			{
				setColor(JGColor.green);
				setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 35));
				drawString(levelUpText, SCREEN_WIDTH / 2, 96, 0);
			}
		}
		else
		{
			gameEndDelay--;
		}

	}

	@Override
	public void doFrame()
	{
		super.doFrame();
		if (start)
		{
			handlePlayerMovement();

			if (getMouseButton(1))
			{
				mouseWasPressed = true;
			}
			else
			{
				if (mouseWasPressed)
				{
					Click();
				}
				mouseWasPressed = false;
			}
			spawnTimer++;
			bossSpawnTimer++;
			bombSpawnTimer++;
			if (!bossSpawned && bossSpawnTimer >= BOSS_SPAWN_DELAY)
			{
				spawnBossZombie();
				bossSpawned = true;
			}
			if (bombSpawnTimer >= BOMB_SPAWN_DELAY)
			{
				spawnBomb();
				bombSpawnTimer = 0;
			}
			if (spawnTimer > spawnDelay)
			{
				spawnRandomZombie();
				spawnTimer = 0;
				spawnDelay = getNormalSpawnDelay();
			}
			if (levelUpTextTimer > 0)
			{
				levelUpTextTimer--;
			}
			if (milestoneEffectTimer > 0)
			{
				milestoneEffectTimer--;
			}
			checkCollision(CollisionIds.PEA, CollisionIds.ZOMBIES);
			checkCollision(CollisionIds.PLANTS_PEASHOOTER, CollisionIds.ZOMBIES);
		}
		moveObjects();
	}

	private void Click()
	{
		int mouseX = getMouseX();
		int mouseY = getMouseY();
		int gridX = (mouseX - GRID_START_X) / GRID_CELL_WIDTH;
		int gridY = (mouseY - GRID_START_Y) / GRID_CELL_HEIGHT;
		if (gridX == 0 && gridY >= 0 && gridY < GRID_ROWS)
		{
			movePlayerToRow(gridY);
		}
	}

	private void handlePlayerMovement()
	{
		boolean upPressed = getKey(key_up);
		boolean downPressed = getKey(key_down);
		if (upPressed && !upWasPressed)
		{
			movePlayerToRow(playerRow - 1);
		}
		if (downPressed && !downWasPressed)
		{
			movePlayerToRow(playerRow + 1);
		}
		upWasPressed = upPressed;
		downWasPressed = downPressed;
	}

	private void movePlayerToRow(int row)
	{
		if (playerPeaShooter == null || row < 0 || row >= GRID_ROWS)
		{
			return;
		}
		playerRow = row;
		playerPeaShooter.setGridPosition(playerRow, GRID_START_X, getPlayerY());
	}

	private int getPlayerY()
	{
		return GRID_START_Y + playerRow * GRID_CELL_HEIGHT;
	}

	private void spawnRandomZombie()
	{
		int row = random.nextInt(GRID_ROWS);
		int y = GRID_START_Y + row * GRID_CELL_HEIGHT;
		int rand = random.nextInt(100);
		if (playerLevel < 4)
		{
			new BasicZombie(this, SCREEN_WIDTH, y, row);
		}
		else if (playerLevel < 8)
		{
			if (rand <= 75)
			{
				new BasicZombie(this, SCREEN_WIDTH, y, row);
			}
			else
			{
				new ConeheadZombie(this, SCREEN_WIDTH, y, row);
			}
		}
		else if (rand <= 70)
		{
			new BasicZombie(this, SCREEN_WIDTH, y, row);
		}
		else if (rand <= 95)
		{
			new ConeheadZombie(this, SCREEN_WIDTH, y, row);
		}
		else
		{
			new BucketZombie(this, SCREEN_WIDTH, y, row);
		}
	}

	private void spawnBossZombie()
	{
		int row = 2;
		bossZombie = new BossZombie(this, SCREEN_WIDTH, GRID_START_Y + row * GRID_CELL_HEIGHT, row);
	}

	private void spawnBomb()
	{
		if (playerPeaShooter == null)
		{
			return;
		}
		new Bomb(this, GRID_START_X, getPlayerY(), playerRow);
		if (bossZombie != null && bossZombie.isRaging())
		{
			spawnRageBombs();
		}
	}

	private void spawnRageBombs()
	{
		boolean[] usedRows = new boolean[GRID_ROWS];
		usedRows[playerRow] = true;
		int bombsCreated = 0;
		while (bombsCreated < 2)
		{
			int row = random.nextInt(GRID_ROWS);
			if (!usedRows[row])
			{
				usedRows[row] = true;
				new Bomb(this, GRID_START_X, GRID_START_Y + row * GRID_CELL_HEIGHT, row);
				bombsCreated++;
			}
		}
	}

	public void addZombieToRow(int row)
	{
		if (row >= 0 && row < GRID_ROWS)
		{
			zombiesInRow[row]++;
		}
	}

	public void removeZombieFromRow(int row)
	{
		if (row >= 0 && row < GRID_ROWS && zombiesInRow[row] > 0)
		{
			zombiesInRow[row]--;
		}
	}

	public boolean hasZombieInRow(int row)
	{
		return row >= 0 && row < GRID_ROWS && zombiesInRow[row] > 0;
	}

	public int getPlayerRow()
	{
		return playerRow;
	}

	public void destroyPlantAtRow(int row)
	{
		if (playerPeaShooter != null && playerRow == row)
		{
			playerPeaShooter.remove();
		}
	}

	private int getNormalSpawnDelay()
	{
		return MIN_ZOMBIE_SPAWN_DELAY + random.nextInt(MAX_ZOMBIE_SPAWN_DELAY - MIN_ZOMBIE_SPAWN_DELAY + 1);
	}

	public void recordZombieKill(int points)
	{
		totalKills++;
		score += points;
		if (playerLevel >= MAX_PLAYER_LEVEL)
		{
			return;
		}
		killsTowardNextLevel++;
		if (killsTowardNextLevel >= getKillsNeededForNextLevel())
		{
			killsTowardNextLevel = 0;
			levelUpPlayer();
		}
	}

	private void levelUpPlayer()
	{
		playerLevel++;
		playerPeaShooter.updatePeaCountForLevel(playerLevel);
		String upgradeText = upgradePlayerStat();
		if (playerLevel == 4 || playerLevel == 8 || playerLevel == 12)
		{
			upgradeText += " / Peas x" + playerPeaShooter.getPeaCount();
			startMilestoneEffect(playerLevel);
		}
		levelUpText = "Level " + playerLevel + "! " + upgradeText;
		levelUpTextTimer = 120;
	}

	private void startMilestoneEffect(int level)
	{
		milestoneEffectLevel = level;
		milestoneEffectTimer = MILESTONE_EFFECT_TIME;
	}

	private String upgradePlayerStat()
	{
		boolean canUpgradeSpeed = !playerPeaShooter.isAttackSpeedMaxed();
		boolean canUpgradeDamage = !playerPeaShooter.isDamageMaxed();
		if (!canUpgradeSpeed && !canUpgradeDamage)
		{
			return "Stats Maxed";
		}
		if (canUpgradeDamage)
		{
			playerPeaShooter.increaseDamage();
		}
		if (canUpgradeSpeed)
		{
			playerPeaShooter.increaseAttackSpeed();
		}
		if (canUpgradeDamage && canUpgradeSpeed)
		{
			return "Damage Up / Speed Up";
		}
		return canUpgradeDamage ? "Damage Up" : "Attack Speed Up";
	}

	private int getKillsNeededForNextLevel()
	{
		if (playerLevel >= 12)
		{
			return 15;
		}
		if (playerLevel >= 8)
		{
			return 12;
		}
		if (playerLevel >= 4)
		{
			return 8;
		}
		return 5;
	}

	private void drawPlayerStats()
	{
		setColor(JGColor.black);
		setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 20));
		String killsText = playerLevel >= MAX_PLAYER_LEVEL ? "MAX" : killsTowardNextLevel + "/" + getKillsNeededForNextLevel();
		drawString("Lv " + playerLevel + "  Kills " + killsText + "  Total " + totalKills + "  Score " + score, 19, 24, -1);
		if (playerPeaShooter != null)
		{
			setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 17));
			drawString("Damage " + String.format("%.1f", playerPeaShooter.getDamage()) + "  Speed "
					+ playerPeaShooter.getShootDelay() + "  Peas x" + playerPeaShooter.getPeaCount(), 19, 51, -1);
			drawString("Damage Up " + playerPeaShooter.getDamageUpgradeCount() + "/"
					+ playerPeaShooter.getMaxDamageUpgrades() + "  Speed Up "
					+ playerPeaShooter.getAttackSpeedUpgradeCount() + "/" + playerPeaShooter.getMaxAttackSpeedUpgrades(), 19, 76, -1);
		}
	}

	private void drawGameplayText()
	{
		int x = 575;
		int y = 24;
		setColor(JGColor.black);
		setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 18));
		drawString("PEA MODE", x, y, -1);
		setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 16));
		drawString("Move: Up/Down or click col. 1", x, y + 26, -1);
		drawString("Shoot zombies  |  Kills level up  |  Lv 4/8/12 + peas", x, y + 51, -1);
	}

	private void drawMilestoneEffect()
	{
		if (milestoneEffectTimer <= 0)
		{
			return;
		}

		int age = MILESTONE_EFFECT_TIME - milestoneEffectTimer;
		int pulse = age / 5;
		int x = GRID_START_X;
		int y = getPlayerY();
		JGColor mainColor = getMilestoneColor();
		JGColor accentColor = milestoneEffectLevel == 12 ? JGColor.red : JGColor.white;

		setColor(mainColor);
		drawRect(x - 10 - pulse, y - 10 - pulse, GRID_CELL_WIDTH + 20 + pulse * 2,
				GRID_CELL_HEIGHT + 20 + pulse * 2, false, false);
		drawRect(x - 4, y - 4, GRID_CELL_WIDTH + 8, GRID_CELL_HEIGHT + 8, false, false);

		setColor(accentColor);
		for (int i = 0; i < 4; i++)
		{
			int sparkleSize = 8 + i * 2;
			int sparkleY = y + 8 + i * 22;
			drawRect(x - 18 - pulse / 2, sparkleY, sparkleSize, sparkleSize, true, false);
			drawRect(x + GRID_CELL_WIDTH + 10 + pulse / 2, sparkleY + 10, sparkleSize, sparkleSize, true, false);
		}

		setColor(mainColor);
		setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 26));
		drawString("LV " + milestoneEffectLevel, x + GRID_CELL_WIDTH / 2, y - 28, 0);
	}

	private JGColor getMilestoneColor()
	{
		if (milestoneEffectLevel == 4)
		{
			return JGColor.green;
		}
		if (milestoneEffectLevel == 8)
		{
			return JGColor.cyan;
		}
		return JGColor.orange;
	}

	public void onPeaShooterRemoved(Pea_Shooter peaShooter)
	{
		if (peaShooter == playerPeaShooter)
		{
			playerPeaShooter = null;
			endGame();
		}
	}

	public void endGame()
	{
		if (start)
		{
			start = false;
			gameEndDelay = 1;
		}
	}

	public void winGame()
	{
		if (start)
		{
			playerWon = true;
			start = false;
			gameEndDelay = 1;
		}
	}
}
