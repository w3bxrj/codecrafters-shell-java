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

        Set<String> builtins = Set.of("exit","echo", "type", "pwd","cd");

        File currentDir = new File(System.getProperty("user.dir")).getAbsoluteFile();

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
                System.out.println(currentDir.getAbsolutePath());

            else if(cmd.startsWith("cd "))
            {
                String arg = cmd.substring(3).trim();

                File target;

                if(arg.equals("~"))
                {
                    String HOME = System.getenv("HOME");

                    target = HOME != null ? new File(HOME) : new File("null");
                }
                else
                {
                    target = new File(arg);

                    if(!target.isAbsolute())
                        target = new File(currentDir,arg);

                }

                target = target.toPath().normalize().toAbsolutePath().toFile();

                if(target.exists() && target.isDirectory())
                    currentDir = target;
                else 
                    System.out.println("cd: " + arg + ": No such file or directory");
            }
                
            else
            {
                String[] parts = cmd.split("\\s+");

                String command = parts[0];

                File executable = findExecutable(command);

                if(executable != null)
                {
                    ProcessBuilder pb = new ProcessBuilder(Arrays.asList(parts));

                    pb.directory(currentDir);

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
