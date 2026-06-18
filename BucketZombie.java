package game;

import jgame.JGColor;
import jgame.JGObject;

public class BucketZombie extends JGObject {
    private static final double BASE_SPEED = -0.25;
    private static final double ICE_SLOW_MULTIPLIER = 0.7;
    private static final int ICE_SLOW_TIME = 300;
    private double hp = 60;
    private double fullHp = 60;
    private main game;
    private boolean eating = false;
    private boolean killCounted = false;
    private boolean rowCounted = true;
    private int slowTimer = 0;
    private int row;

    public BucketZombie(main game, double x, double y, int row) {
        super(TypeIds.ZOMBIES, true, x, y, CollisionIds.ZOMBIES, ImageIds.BUCKET_VISUAL);
        this.game = game;
        this.row = row;
        this.game.addZombieToRow(row);
        this.xspeed = getMoveSpeed();
    }

    @Override
    public void move() {
        if (!game.start) {
            this.remove();
        }
        updateSlowTimer();
        if (eating) {    
            xspeed = 0;
        } else {
            xspeed = getMoveSpeed();
        }
        if (x <= 0) {
            game.endGame();
        }
        eating = false;
    }

    @Override
    public void hit(JGObject obj) {
        if (obj instanceof Pea_Shooter ps) {
            ps.hp--;
            eating = true;
            if (ps.hp <= 0) {
                ps.remove();
            }
        } 
        if (obj instanceof Pea p) {
            p.remove();
            hp -= p.getDamage();
            if (p.isIcePea()) {
                slowTimer = ICE_SLOW_TIME;
            }
            if (hp <= 0) {
                countKill();
                this.remove();
            }
        }
    }

    @Override
    public void paint() {
        double pct = (double) hp / fullHp;
        game.setColor(slowTimer > 0 ? JGColor.blue : JGColor.cyan);
        game.drawRect(x, y - 10, 30 * pct, 5, true, false);
    }
    private void countKill() {
        if (!killCounted) {
            killCounted = true;
            game.recordZombieKill(main.BUCKET_ZOMBIE_SCORE);
        }
    }

    private double getMoveSpeed() {
        return slowTimer > 0 ? BASE_SPEED * ICE_SLOW_MULTIPLIER : BASE_SPEED;
    }

    private void updateSlowTimer() {
        if (slowTimer > 0) {
            slowTimer--;
        }
    }

    @Override
    public void remove() {
        if (rowCounted) {
            rowCounted = false;
            game.removeZombieFromRow(row);
        }
        super.remove();
    }

}
