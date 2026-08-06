import java.util.Scanner;
import java.util.ArrayList;

public class BossR extends Rooms{
    private Boss enemy;

    public BossR(){
        super();
        int random = (int) (Math.random() * 2);
        if (random == 0){
            this.enemy = new Boss("Steel Guardian", 20, 30);
        } else {
            this.enemy = new NetherDragon("Nether Dragon", 30, 30);
        }
        this.info = "Boss Room";
    }

    public void interact(Player player, Dungeon dungeon){
        Scanner scanner = new Scanner(System.in);
        boolean firstTurn = true;
        while (this.enemy.isAlive() && player.isAlive()) {
            if (firstTurn) {
                System.out.println("You have encountered a Boss!");
            } else {
                System.out.println("Try Again to defeat the Boss!");
            }
            
            System.out.println("Deal as much damage in one turn in order to defeat the Boss!");

            if (player.hasGodlyPowers()){
                System.out.println("Would you like to use your godly powers? Yes (1), No (2)");
                int decision = scanner.nextInt();
                if (decision == 1){
                    int godlyIndex = -1;
                    for (int i = 0; i < player.getInventory().length; i++) {
                        if (player.getInventory()[i] != null && "Godly Powers".equals(player.getInventory()[i].getName())) {
                            godlyIndex = i;
                            break;
                        }
                    }

                    if (godlyIndex != -1) {
                        player.getInventory()[godlyIndex].use(player, this.enemy);
                    }

                    if (this.enemy.getHealth() <= 0) {
                        System.out.println("Your divine power shattered the enemy's defenses!");
                        break;
                    } else {
                        System.out.println("Boss Health: " + this.enemy.getHealth());
                    }
                }
            }

            boolean hasWeapon = false;
            int weaponCount = 0;
            ArrayList<Integer> weaponIndex = new ArrayList<Integer>();

            for (int i = 0; i < player.getInventory().length; i++) {
                if (player.getInventory()[i] != null) { 
                    String itemName = player.getInventory()[i].getName();
                    if (("Sword".equals(itemName) || "Frosted Sword".equals(itemName)) && player.getInventory()[i].getHealth() > 0) {
                        hasWeapon = true;
                        weaponCount++;
                        weaponIndex.add(i); 
                    }
                }
            }

            if (hasWeapon) {
                System.out.println("Would you like to use your weapon? Yes (1), No (2)");
                int decision = scanner.nextInt();
                
                if (decision == 1) {
                    System.out.println("Select Weapon: ");
                    System.out.print("|");
                    
                    for (int i = 0; i < weaponCount; i++) {
                        int actualInventoryIndex = weaponIndex.get(i);
                        String weaponName = player.getInventory()[actualInventoryIndex].getName();
                        int weaponHealth = player.getInventory()[actualInventoryIndex].getHealth();
                        System.out.print(" " + weaponName + " [HP: " + weaponHealth + "] (" + (i + 1) + ") |");
                    }

                    System.out.println();
                    int weaponChoice = scanner.nextInt();
                    
                    if (weaponChoice >= 1 && weaponChoice <= weaponCount) {
                        int chosenInventoryIndex = weaponIndex.get(weaponChoice - 1);
                        
                        player.getInventory()[chosenInventoryIndex].use(this.enemy);
                        System.out.println("Boss Health: " + this.enemy.getHealth());

                        if (player.getInventory()[chosenInventoryIndex].getHealth() <= 0) {
                            System.out.println("Your " + player.getInventory()[chosenInventoryIndex].getName() + " shattered!");
                            player.removeItem(chosenInventoryIndex);
                        }
                    } else {
                        System.out.println("Invalid selection.");
                    }
                }
            }

            if (this.enemy.getHealth() > 0) {
                System.out.println("Select a damage boost: Magical (1), Physical (2), True(3)");
                int magic = (int) (Math.random() * 6);
                int physical = (int) (Math.random() * 3);
                int truedamage = (int) (Math.random() * 4);

                int choice = scanner.nextInt();
                if (choice == 1) {
                    this.enemy.takeDamage(player.getAttack() + magic);
                } else if (choice == 2) {
                    this.enemy.takeDamage(player.getAttack() + physical);
                } else if (choice == 3) {
                    this.enemy.takeDamage(player.getAttack() + truedamage);
                }

                if (this.enemy.getHealth() > 0) {
                    System.out.println("You failed to defeat the Boss! Brace for impact!");
                    this.enemy.bossAttack(player);
                }
            }

            firstTurn = false;
        }


        if (this.enemy.getHealth() <= 0) {
            System.out.println("You have defeated the Boss!");
            System.out.println(player.getName() + "'s armor has increased by: " + player.plusArmor());
            System.out.println(player.getName() + "'s health has been restored to 100");
            player.setHealth(100);
            player.printStats();
        }
    }
}