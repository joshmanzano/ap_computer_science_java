public class FrostedSword extends Equipment{
    public FrostedSword(){
        super("Frosted Sword", 35); 
    }

    public void use(Boss enemy){
        enemy.takeDamage(this.damage);
        this.health --;
    }
}