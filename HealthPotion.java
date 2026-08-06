public class HealthPotion extends Equipment{
    private int healing;

    public HealthPotion(){
        super("Health Potion");
        this.healing = (int) (Math.random() * 20);
        if (this.healing < 5){
            this.healing = 5;
        }
    }

    public void use(Player player){
        player.setHealth(player.getHealth() + this.healing);
        System.out.println(player.getName() + " used a health potion and restored " + this.healing + " health!");
        player.printStats();
    }
}