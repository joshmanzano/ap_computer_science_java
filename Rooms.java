import java.util.Scanner;

public class Rooms{
    protected String info;
    protected boolean discovered;
    protected Equipment item;

    public Rooms(){
        this.info = "Empty Room";
        this.discovered = false;
    }

    public Rooms(String roomName, Equipment item){
        this.info = roomName;
        this.discovered = false;
        this.item = item;
    }

    public String getRoomType(){
        return this.info;
    }

    public boolean isdiscovered(){
        return this.discovered;
    }

    public boolean discover(){
        if (this.discovered){
            System.out.println("You have already discovered this room before.");
            return false;
        } else {
            this.discovered = true;
        }
        return true;
    }

    public void interact(Player player, Dungeon dungeon){
        if (this.info.equals("Goal Room")){
            System.out.println("You found found the Goal!");
        } else if (this.info.equals("Starting Room")){
            player.addToInv(this.item);
        } else {
            System.out.println("You have entered an empty room.");
            int random = (int) (Math.random() * 5);
            random = 5;
            if (player.hasGodlyPowers() && random == 5){
                Scanner scanner = new Scanner(System.in);
                System.out.println("Would you like to use your godly powers? Yes (1), No (2)");
                int decision = scanner.nextInt();
                int godlyIndex = -1;
                for (int i = 0; i < player.getInventory().length; i++) {
                    if (player.getInventory()[i] != null && "Godly Powers".equals(player.getInventory()[i].getName())) {
                        godlyIndex = i;
                        break;
                    }
                }

                if (decision == 1){
                    if (godlyIndex != -1) {
                        player.getInventory()[godlyIndex].use(player, dungeon);
                    }
                }

            }

            System.out.println("Continue exploring the dungeon until you find the Goal or a Portal!");
        }

    }
}