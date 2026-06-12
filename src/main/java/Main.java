import java.io.File;
import java.util.Scanner;
import java.util.Set;

public class Main {
    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        Set<String> builtins = Set.of("exit","echo", "type");

        while(true)
        {

            System.out.print("$ ");

            String cmd = sc.nextLine();
            
            if(cmd.equals("exit"))
                break;
            
            else if(cmd.startsWith("echo "))
                System.out.println(cmd.substring(5 ));

            else if(cmd.startsWith("type "))
            {
                String arg = cmd.substring(5);

                if (builtins.contains(arg))
                    System.out.println(arg + " is a shell builtin");
                else 
                {
                    String path = System.getenv("PATH");

                    String[] dirs = path.split(File.pathSeparator);

                    boolean found = false;

                    for(String dir : dirs)
                    {
                        File file = new File(dir, arg);

                        if(file.exists() && file.canExecute())
                        {
                            System.out.println(arg + " is " + file.getAbsolutePath());
                            found = true;
                            break;
                        }
                    }

                    if(!found)
                        System.out.println(arg + ": not found");
                }
                
            }
                
            else
                System.out.println(cmd + ": command not found");

        }

        sc.close();
    }
}
