public class EnemyR extends Rooms{
    private Mob enemy;

    public EnemyR(){
        super();
        this.enemy = new Mob();
        this.info = "Enemy Room";
    }

    public void interact(Player player, Dungeon dungeon){
        System.out.println("You have encountered an enemy!");
        
        if (player.hasGodlyPowers()){
            System.out.println("Ancient cosmic energy ripples across the room! The enemy is completely unmade and erased from existence.");
            return;
        }

        int random = (int) (Math.random() * 31);
        System.out.println(player.getName() + " has been attacked by an enemy! Health has decreased by "+ player.takeDamage(random) + ".");
        player.printStats();
    }
}