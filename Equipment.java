public class Equipment{
    protected String name;
    protected int damage;
    protected int health;

    public Equipment(String name){
        this.name = name;
    }

    public Equipment(String name, int damage){
        this.name = name;
        this.damage = damage;
        this.health = 3;
    }

    public String getName(){
        return this.name;
    }

    public void use(){
    }

    public void use(Player player, Dungeon dungeon){
    }

    public void use(Player player){
    }

    public void use(Player player, Boss boss){
    }

    public int getHealth(){
        return this.health;
    }
    
    public void use(Boss enemy){
        enemy.takeDamage(this.damage);
        this.health --;
    }
}