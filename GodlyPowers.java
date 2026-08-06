import java.util.Scanner;
public class GodlyPowers extends Equipment{
    public GodlyPowers(){
        super("Godly Powers"); 
    }

    public void use(Player player, Dungeon dungeon) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("You have called upon your godly powers. Use them wisely!");
        System.out.println("Select an action: Heal (1), Teleport (2)");
        int choice = scanner.nextInt();

        if (choice == 1) {
            player.setHealth(200); 
            System.out.println("Divine light overhealed " + player.getName() + "!");
            player.printStats();
        } else if (choice == 2) {
            while (1 != 0){
                System.out.print("Enter Target Row (0 to " + (dungeon.getDungeon().length - 1) + "): ");
                int targetRow = scanner.nextInt();
                System.out.print("Enter Target Col (0 to " + (dungeon.getDungeon()[0].length - 1) + "): ");
                int targetCol = scanner.nextInt();

                if (targetRow >= 0 && targetRow < dungeon.getDungeon().length && 
                    targetCol >= 0 && targetCol < dungeon.getDungeon()[0].length) {
                    player.setLocation(targetRow ,targetCol);
                    System.out.println("Flash! You have warped across space.");
                    dungeon.getDungeon()[player.getCurRow()][player.getCurCol()].interact(player, dungeon);
                    break;
                } else {
                    System.out.println("Invalid dimensions! Teleport failed.");
                }
            }
        } else {
            System.out.println("Invalid selection.");
        }
    }

    public void use(Player player, Boss enemy) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("You have called upon your godly powers. Use them wisely!");
        System.out.println("Select an action: Heal (1), Instakill Enemy (2)");
        int choice = scanner.nextInt();

        if (choice == 1) {
            player.setHealth(200); 
            System.out.println("Divine light overhealed " + player.getName() + "!");
            player.printStats();
        } else if (choice == 2) {
            if (enemy != null && enemy.isAlive()) {
                enemy.takeDamage(999999); 
                System.out.println("You unleash a freezing glacial surge! Ice instantly encases the target, shattering their frozen form into a million glittering shards.");
            } else {
                System.out.println("No active enemy to strike!");
            }
        } else {
            System.out.println("Invalid selection.");
        }
    }

}