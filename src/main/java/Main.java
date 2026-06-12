import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {

        while(true)
        {

            System.out.print("$ ");

            Scanner sc = new Scanner(System.in);

            String cmd = sc.nextLine();
            
            if(cmd.equals("exit"))
                break;
            
            else if(cmd.startsWith("echo"))
                System.out.println(cmd.substring(5 ));

            else if(cmd.startsWith("type"))
            {
                if(cmd.substring(5).equals("exit") || cmd.substring(5).equals("echo") || cmd.substring(5).equals("type"))
                    System.out.println(cmd.substring(5) + " is a shell builtin");
                else
                    System.out.println(cmd.substring(5) + ": not found");
            }
                
            else
                System.out.println(cmd + ": command not found");

        }
    }
}
