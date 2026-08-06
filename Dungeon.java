public class Dungeon{
        protected Rooms[][] dungeon;
        protected int row;
        protected int col;
        protected int goalRow;
        protected int goalCol;
    
    public Dungeon(int row, int col){
        this.dungeon = new Rooms[row][col];
        this.row = row;
        this.col = col;

        for (row = 0; row < this.dungeon.length; row++){
            for (col = 0; col < this.dungeon[0].length; col++){
                dungeon[row][col] = Dungeon.randomRoom();
            }
        }

        this.setRoom(0, 0, new Rooms("Starting Room", new Equipment("Bread")));
        this.dungeon[0][0].discover();
    }

    public void setGoal(){
        this.goalRow = (int) (Math.random() * this.dungeon.length);
        this.goalCol = (int) (Math.random() * this.dungeon[0].length);
        this.setRoom(this.goalRow, this.goalCol, new Rooms("Goal Room", new Equipment("Trophy")));

        boolean canGoUp = this.goalRow > 0;
        boolean canGoDown = this.goalRow < this.dungeon.length - 1;
        boolean canGoRight = this.goalCol < this.dungeon[0].length - 1;
        boolean canGoLeft = this.goalCol > 0;
        
        int bossRow = this.goalRow;
        int bossCol = this.goalCol;
        boolean bossPlaced = false;

        while (!bossPlaced) {
        int randomDirection = (int) (Math.random() * 4);
        
            if (randomDirection == 0 && canGoUp) {
                bossRow = goalRow - 1;
                bossPlaced = true;
            } else if (randomDirection == 1 && canGoDown) {
                bossRow = goalRow + 1;
                bossPlaced = true;
            } else if (randomDirection == 2 && canGoLeft) {
                bossCol = goalCol - 1;
                bossPlaced = true;
            } else if (randomDirection == 3 && canGoRight) {
                bossCol = goalCol + 1;
                bossPlaced = true;
            }
        }

        this.setRoom(bossRow, bossCol, new BossR());
    }


    public void setGoal(int row, int col){
        this.setRoom(row, col, new Rooms("Goal Room", new Equipment("Trophy")));
        this.goalRow = row;
        this.goalCol = col;

        boolean canGoUp = this.goalRow > 0;
        boolean canGoDown = this.goalRow < this.dungeon.length - 1;
        boolean canGoRight = this.goalCol < this.dungeon[0].length - 1;
        boolean canGoLeft = this.goalCol > 0;
        
        int bossRow = this.goalRow;
        int bossCol = this.goalCol;
        boolean bossPlaced = false;

        while (!bossPlaced) {
        int randomDirection = (int) (Math.random() * 4);
        
            if (randomDirection == 0 && canGoUp) {
                bossRow = goalRow - 1;
                bossPlaced = true;
            } else if (randomDirection == 1 && canGoDown) {
                bossRow = goalRow + 1;
                bossPlaced = true;
            } else if (randomDirection == 2 && canGoLeft) {
                bossCol = goalCol - 1;
                bossPlaced = true;
            } else if (randomDirection == 3 && canGoRight) {
                bossCol = goalCol + 1;
                bossPlaced = true;
            }
        }

        this.setRoom(bossRow, bossCol, new BossR());
    }

    public static Rooms randomRoom(){
        int random = (int) (Math.random() * 100);
        if (random <= 2) return new ChoiceR(); 
        if (random <= 34) return new TreasureR();
        if (random <= 68) return new EnemyR();
        
        return new Rooms();
    }

    public Rooms[][] getDungeon(){
        return this.dungeon;
    }

    public void setRoom(int row, int col, Rooms room){
        this.dungeon[row][col] = room;
    }

    public void printDungeonMap(int pRow, int pCol){
        for (int row = 0; row < this.dungeon.length; row++){
            for (int col = 0; col < this.dungeon[0].length; col++){
                    System.out.print("|");
                if (dungeon[row][col].isdiscovered()){
                    String RType = "";

                    if (dungeon[row][col].getRoomType().equals("Choice Room")){
                        RType = "C";
                    }

                    if (dungeon[row][col].getRoomType().equals("Empty Room")){
                        RType = " ";
                    }

                    if (dungeon[row][col].getRoomType().equals("Treasure Room")){
                        RType = "T";
                    } 

                    if (dungeon[row][col].getRoomType().equals("Enemy Room")){
                        RType = "E";
                    }

                    if (dungeon[row][col].getRoomType().equals("Starting Room")){
                        RType = "S";
                    }

                    if (dungeon[row][col].getRoomType().equals("Goal Room")){
                        RType = "G";
                    }

                    if (dungeon[row][col].getRoomType().equals("Boss Room")){
                        RType = "B";
                    }

                    if((row == pRow) && (col == pCol)){
                        RType = "P";
                    }

                    System.out.print(RType);
                } else {
                    System.out.print("?");
                }
            }
            
            System.out.print("|");
            System.out.print("\n");
        }
    }

    public int getGoalRow(){
        return this.goalRow;
    }

    public int getGoalCol(){
        return this.goalCol;
    }
    
}