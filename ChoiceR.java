import java.util.Scanner;

public class ChoiceR extends Rooms{


    public ChoiceR(){
        super ();
        this.info = "Choice Room";
        
    }

    public void interact(Player player, Dungeon dungeon){
        Scanner scanner = new Scanner(System.in);
        int room = (int) (Math.random() * 3);
        int choice = 0;

        if (room == 0){
            System.out.println("You have encountered a well...");
            System.out.println("What will you do? Drink it (1), Make a wish (2), Do nothing (3)");
            choice = scanner.nextInt();

            if (choice == 1){
                int random = (int) (Math.random() * 2);

                if (random == 0){
                    player.setHealth(player.getHealth() + 50);
                    System.out.println("You have drank out of the well of life!");
                    System.out.println(player.getName() + "'s health has increased by 50!.");
                } else {
                    player.setHealth(player.getHealth() - 50);
                    System.out.println("You have drank out of the well of death!");
                    System.out.println(player.getName() + "'s health has decreased by 50!.");
                }
            }

            if (choice == 2){
                int random = (int) (Math.random() * 2);
                System.out.println("What do you wish for? Life (1), Power (2), or leave it up to fate (3)");
                int decision = scanner.nextInt();
                if (decision == 1){
                    if (random == 0){
                        player.setHealth(100);
                        System.out.println("Your wish was granted by the Gods!");
                        System.out.println(player.getName() + "'s health has been restored to 100!.");
                    } else {
                        player.setHealth(player.getHealth() + 10);
                        System.out.println("Your wish was ignored by the Gods, but your hope has fufiled your desires.");
                        System.out.println(player.getName() + "'s health restored by 10");
                    }
                }

                if (decision == 2){
                    player.plusAttack(30);
                    System.out.println("You've been blessed with increased power!");
                }

                if (decision == 3){
                    if (random == 0){
                        System.out.println("The Gods have given you their blessings!");
                        player.plusAttack(10);
                        player.plusArmor(20);
                    } else {
                        System.out.println("Your fate is undecided.");
                    }
                }
            }

            if (choice == 3){
                System.out.println("Nothing happend.");
            }
        }

        if (room == 1){
            System.out.println("You have encountered the Divine Statue...");
            System.out.println("What will you do? Make an offering (1), Summon the Divine (2), Do nothing (3)");
            choice = scanner.nextInt();

            if (choice == 1){
                int random = (int) (Math.random() * 2);
                if (random == 0){
                    System.out.println("The Goddess has accepted your offerings!");
                    player.getRandomEquipment();
                } else {
                    System.out.println("The Goddess rejected your offerings.");
                }
            }

            if (choice == 2){
                int random = (int) (Math.random() * 3);
                if (random == 0 || random == 1){
                    System.out.println("Divinity has answered your call!");
                    System.out.println("What do you ask? Aid me in my journey (1), Give me powers of a God (2)");
                    choice = scanner.nextInt();
                    
                    if (choice == 1){
                        player.plusAttack(30);
                        System.out.println("You've been blessed with increased power!");
                    }
                    
                    if (choice == 2){
                        if (!player.hasGodlyPowers()){
                            System.out.println("Will you use your powers wisely? Yes (1), No (2)");
                            choice = scanner.nextInt();

                            if (choice == 1){
                                System.out.println("You have been granted the powers of a God!");
                                player.addToInv(new GodlyPowers());
                            }

                            if (choice == 2){
                                System.out.println("They have deemed you unworthy.");
                            }
                        } else {
                            System.out.println("You have already been blessed with divinity.");
                        }
                    }

                } else {
                    System.out.println("No one responded.");
                }
            }

            if (choice == 3){
                System.out.println("Nothing Happened");
            }
        }

        if (room == 2){
            System.out.println("You have encountered a interdimensional portal...");
            System.out.println("What will you do? Walk through it (1), Do nothing (2)");
            choice = scanner.nextInt();

            if (choice == 1){
                System.out.println("Reality warps around you as you step into the cosmic void...");
                player.traveledThroughPortal = true; 
            }

            if (choice == 2){
                System.out.println("Nothing Happened");
            }
        }
        
        
        player.printStats();
    }
        
}

