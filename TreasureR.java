public class TreasureR extends Rooms{
    private int loot; // Add currency for shops? 

    public TreasureR(){
        super ();
        this.loot = 0;
        this.info = "Treasure Room";
    }

    public void interact(Player player, Dungeon dungeon){
        System.out.println("You have encountered a treasure!");
        int random = (int) (Math.random() * 3);
        if (random == 0){
            System.out.println(player.getName() + "'s armor has increased by: " + player.plusArmor());
            player.printStats();
        }

        if (random == 1){
            System.out.println(player.getName() + "'s attack has increased by: " + player.plusAttack());
            player.printStats();
            player.printInventory();
        }

        if (random == 2){
            random = (int) (Math.random() * 8);
            if (random == 7){
                System.out.println("You have found a Frosted Sword!");
                player.addToInv(new FrostedSword());
            } else if (random == 6 || random == 5){
                System.out.println("You have found a health potion!");
                player.addToInv(new HealthPotion());
            } else {
                System.out.println("You have found a sword!");
                player.addToInv(new Equipment("Sword", 5));
            }
        }
    }

}