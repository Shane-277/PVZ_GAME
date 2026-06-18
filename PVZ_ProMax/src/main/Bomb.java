package main;

import jgame.JGObject;

public class Bomb extends JGObject
{
	private static final int EXPLODE_DELAY = 90;
	private static final int EXPLODE_DISPLAY_TIME = 24;

	private main game;
	private int row;
	private int timer = EXPLODE_DELAY;
	private int explodeTimer = EXPLODE_DISPLAY_TIME;
	private boolean exploded = false;
	private String currentImage = ImageIds.BOMB_VISUAL;

	public Bomb(main game, double x, double y, int row)
	{
		super(TypeIds.BOMB, true, x, y, 0, ImageIds.BOMB_VISUAL);
		this.game = game;
		this.row = row;
	}

	@Override
	public void move()
	{
		if (!game.start)
		{
			remove();
			return;
		}
		if (exploded)
		{
			explodeTimer--;
			if (explodeTimer <= 0)
			{
				remove();
			}
			return;
		}
		timer--;
		if (timer <= 0)
		{
			exploded = true;
			currentImage = ImageIds.EXPLODE_VISUAL;
			game.destroyPlantAtRow(row);
		}
	}

	@Override
	public void paint()
	{
		game.drawImage(x, y, currentImage);
	}
}
