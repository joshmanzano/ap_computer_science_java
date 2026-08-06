public class Boss{
    protected int damage;
    protected String name;
    protected int health;

    public Boss(String name, int damage, int health){
        this.name = name;
        this.damage = damage;
        this.health = health;
    }

    public void bossAttack(Player player){
        System.out.println(player.getName() + " has been attacked by a " + this.name + "! Health has decreased by "+ player.takeDamage((int) (Math.random() * 21) + 20) + ".");
        player.printStats();
    }

    public void takeDamage(int damage){
        this.health -= damage;
        if (this.health < 0){
            this.health = 0;
        }
    }

    public boolean isAlive(){
        if (this.health <= 0) return false;
        return true;
    }

    public int getAttack(){
        return this.damage;
    }

    public int getHealth(){
        return this.health;
    }

    public String getName(){
        return this.name;
    }
}