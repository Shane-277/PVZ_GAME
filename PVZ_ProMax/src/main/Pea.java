package main;

import jgame.JGObject;

public class Pea extends JGObject
{
	public static final int NORMAL = 0;
	public static final int FIRE = 1;
	public static final int ICE = 2;

	private main game;
	private double damage;
	private int peaType;

	public Pea(main game, double x, double y, double damage, int peaType)
	{
		super(TypeIds.PEA, true, x, y, CollisionIds.PEA, getImageForType(peaType));
		this.xspeed = 8;
		this.game = game;
		this.damage = damage;
		this.peaType = peaType;
	}

	public double getDamage()
	{
		return damage;
	}

	public boolean isIcePea()
	{
		return peaType == ICE;
	}

	private static String getImageForType(int peaType)
	{
		if (peaType == FIRE)
		{
			return ImageIds.FIRE_PEA_VISUAL;
		}
		if (peaType == ICE)
		{
			return ImageIds.ICE_PEA_VISUAL;
		}
		return ImageIds.PEA_VISUAL;
	}

	@Override
	public void move()
	{
		if (!game.start)
		{
			this.remove();
		}
		super.move();
		if (x > main.SCREEN_WIDTH)
		{
			remove();
		}
	}
}
