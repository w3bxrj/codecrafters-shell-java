import java.io.File;
import java.util.Arrays;
import java.util.Scanner;
import java.util.Set;

public class Main {
    
    private static File findExecutable(String command) {

    String path = System.getenv("PATH");

    if(path == null)
        return null;

    String[] dirs = path.split(File.pathSeparator);

    for (String dir : dirs) 
    {
        File file = new File(dir, command);

        if (file.exists() && file.canExecute())
            return file;
        
    }

    return null;

}
    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        Set<String> builtins = Set.of("exit","echo", "type", "pwd");

        while(true)
        {

            System.out.print("$ ");

            String cmd = sc.nextLine();
            
            if(cmd.equals("exit"))
                break;
            
            else if(cmd.startsWith("echo "))
                System.out.println(cmd.substring(5 ));

            else if(cmd.startsWith("echo"))
                System.out.println();

            else if(cmd.startsWith("type "))
            {
                String arg = cmd.substring(5);

                if (builtins.contains(arg))
                    System.out.println(arg + " is a shell builtin");
                else 
                {
                    File executable = findExecutable(arg);

                    if(executable != null)
                        System.out.println(arg + " is " + executable.getAbsolutePath());
                    else 
                        System.out.println(arg + ": not found");

                }
                
            }

            else if(cmd.equals("pwd"))
                System.out.println(System.getProperty("user.dir"));
                
            else
            {
                String[] parts = cmd.split("\\s+");

                String command = parts[0];

                File executable = findExecutable(command);

                if(executable != null)
                {
                    ProcessBuilder pb = new ProcessBuilder(Arrays.asList(parts));

                    // pb.command().set(0, executable.getAbsolutePath());

                    pb.inheritIO();

                    Process process = pb.start();

                    process.waitFor();
                }
                else 
                    System.out.println(command + ": command not found");

            }

        }

        sc.close();
    }
}
