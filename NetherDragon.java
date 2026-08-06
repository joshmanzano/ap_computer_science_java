public class NetherDragon extends Boss{
    protected int damage;
    protected String name;
    protected int health;
    protected int special_damage;
    protected String attackName;
    protected String attackLevel;


    public NetherDragon(String name, int damage, int health){
        super(name, damage, health);
        this.name = name;
        this.damage = damage;
        this.health = health;
    }

    public void bossAttack(Player player){
        int random = (int) (Math.random() * 6);
        if (random == 0){
            this.special_damage = damage * 3;
            this.attackName = "Nether Charge";
            this.attackLevel = "ultimate";
        } else if (random == 1){
            this.special_damage = damage * 2;
            this.attackName = "Dragon Breath";
            this.attackLevel = "special attack";
        } else {
            this.special_damage = damage;
            this.attackName = "Dragon Slash";
            this.attackLevel = "normal attack";
        }

        System.out.println("You have encountered a Nether Dragon!");
        System.out.println(this.name + " used " + this.attackLevel + ": " +this.attackName + "!");
        System.out.println(player.getName() + " has been attacked by a Nether Dragon! Health has decreased by "+ player.takeDamage(this.special_damage) + ".");
        player.printStats();
    }
}