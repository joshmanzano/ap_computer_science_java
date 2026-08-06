import java.util.Scanner;

public class Game{

    public static void main(String args[]){
        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome Player");
        System.out.println("Enter Player name: ");
        String playerName = scanner.nextLine();
        System.out.println("Game loading...");
        Player player1 = new Player(playerName);
        System.out.println("Select Dungeon Difficulty: Easy (1), Moderate (2), Hard (3)");
        int difficulty = scanner.nextInt();

        int mapSize = 4; 
        if (difficulty == 2){
            mapSize = 7;
        }

        if (difficulty == 3){
            mapSize = 10;
        }

        Dungeon dungeon1 = new Dungeon(mapSize, mapSize);
        dungeon1.setGoal(dungeon1.getDungeon().length - 1, dungeon1.getDungeon()[0].length - 1);
        System.out.println("Building Dungeon...");
        System.out.println("You have entered a new dungeon!");
        dungeon1.getDungeon()[player1.getCurRow()][player1.getCurCol()].interact(player1, dungeon1);

        System.out.println("Begin exploring the dungeon until you find the Goal or a Portal!");
        
        while (player1.onGoingGame(dungeon1)){
            dungeon1.printDungeonMap(player1.getCurRow(), player1.getCurCol());
            player1.move(dungeon1);
            
            if (player1.hasTraveled()) {
                System.out.println("A flash of blinding light passes... You have arrived on a completely new dungeon layout!");
                
                int currentRows = dungeon1.getDungeon().length;
                int currentCols = dungeon1.getDungeon()[0].length;
                
                dungeon1 = new Dungeon(currentRows, currentCols);
                dungeon1.setGoal(currentRows - 1, currentCols - 1); 
                
                player1.setLocation(0, 0);
                player1.resetPortalFlag();
            }
        }
        
        if (player1.onGoal(dungeon1)){
            System.out.println("Congratulations, You have completed the dungeon!!! :D");
        } else {
            System.out.println("Game ended! You Died.");
        }
    }
}
