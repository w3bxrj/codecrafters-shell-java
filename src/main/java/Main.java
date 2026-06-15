
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class Main {

    private static List<String> parseCommand(String input) {
        List<String> args = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inSingleQuotes = false;
        boolean inDoubleQuotes = false;
        boolean escaping = false;
        boolean tokenStarted = false;

        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);

            if (escaping) {
                if (inDoubleQuotes) {
                    if (ch == '"' || ch == '\\') {
                        current.append(ch);
                    } else {
                        current.append('\\');
                        current.append(ch);
                    }
                } else {
                    current.append(ch);
                }
                tokenStarted = true;
                escaping = false;
            } else if (ch == '\\' && !inSingleQuotes) {
                if (inDoubleQuotes) {
                    escaping = true;
                    tokenStarted = true;
                } else {
                    escaping = true;
                    tokenStarted = true;
                }
            } else if (ch == '\'' && !inDoubleQuotes) {
                inSingleQuotes = !inSingleQuotes;
                tokenStarted = true;
            } else if (ch == '"' && !inSingleQuotes) {
                inDoubleQuotes = !inDoubleQuotes;
                tokenStarted = true;
            } else if (Character.isWhitespace(ch) && !inSingleQuotes && !inDoubleQuotes) {
                if (tokenStarted) {
                    args.add(current.toString());
                    current.setLength(0);
                    tokenStarted = false;
                }
            } else {
                current.append(ch);
                tokenStarted = true;
            }
        }

        if (escaping) {
            current.append('\\');
            tokenStarted = true;
        }

        if (tokenStarted) {
            args.add(current.toString());
        }

        return args;
    }

    private static File findExecutable(String command) {
        String path = System.getenv("PATH");

        if (path == null) {
            return null;
        }

        String[] dirs = path.split(File.pathSeparator);

        for (String dir : dirs) {
            File file = new File(dir, command);

            if (file.exists() && file.canExecute()) {
                return file;
            }
        }

        return null;
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        Set<String> builtins = Set.of("exit", "echo", "type", "pwd", "cd");
        File currentDir = new File(System.getProperty("user.dir")).getAbsoluteFile();

        while (true) {
            System.out.print("$ ");

            String cmd = sc.nextLine();
            List<String> parts = parseCommand(cmd);

            if (parts.isEmpty()) {
                continue;
            }

            String command = parts.get(0);

            if (command.equals("exit")) {
                break;
            } else if (command.equals("echo")) {
                System.out.println(String.join(" ", parts.subList(1, parts.size())));
            } else if (command.equals("type")) {
                if (parts.size() < 2) {
                    System.out.println("type: not found");
                } else {
                    String arg = parts.get(1);

                    if (builtins.contains(arg)) {
                        System.out.println(arg + " is a shell builtin");
                    } else {
                        File executable = findExecutable(arg);

                        if (executable != null) {
                            System.out.println(arg + " is " + executable.getAbsolutePath());
                        } else {
                            System.out.println(arg + ": not found");
                        }
                    }
                }
            } else if (command.equals("pwd")) {
                System.out.println(currentDir.getAbsolutePath());
            } else if (command.equals("cd")) {
                String arg = parts.size() > 1 ? parts.get(1) : "";

                File target;

                if (arg.equals("~")) {
                    String home = System.getenv("HOME");
                    target = home != null ? new File(home) : new File("null");
                } else {
                    target = new File(arg);

                    if (!target.isAbsolute()) {
                        target = new File(currentDir, arg);
                    }
                }

                target = target.toPath().normalize().toAbsolutePath().toFile();

                if (target.exists() && target.isDirectory()) {
                    currentDir = target;
                } else {
                    System.out.println("cd: " + arg + ": No such file or directory");
                }
            } else {
                File executable = findExecutable(command);

                if (executable != null) {
                    ProcessBuilder pb = new ProcessBuilder(parts);
                    pb.directory(currentDir);
                    pb.inheritIO();

                    Process process = pb.start();
                    process.waitFor();
                } else {
                    System.out.println(command + ": command not found");
                }
            }
        }

        sc.close();
    }
}
