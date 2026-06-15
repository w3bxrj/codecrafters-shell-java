
import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintWriter;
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
                escaping = true;
                tokenStarted = true;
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
            } else if (ch == '>' && !inSingleQuotes && !inDoubleQuotes) {
                if (tokenStarted) {
                    args.add(current.toString());
                    current.setLength(0);
                    tokenStarted = false;
                }

                if (i > 0 && input.charAt(i - 1) == '1') {
                    if (!args.isEmpty() && args.get(args.size() - 1).equals("1")) {
                        args.remove(args.size() - 1);
                        args.add("1>");
                    } else {
                        args.add("1>");
                    }
                } else {
                    args.add(">");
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

    private static int findRedirectIndex(List<String> parts) {
        for (int i = 0; i < parts.size(); i++) {
            if (parts.get(i).equals(">") || parts.get(i).equals("1>")) {
                return i;
            }
        }

        return -1;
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

            int redirectIndex = findRedirectIndex(parts);
            String outputFile = null;

            if (redirectIndex != -1) {
                if (redirectIndex + 1 >= parts.size()) {
                    continue;
                }

                outputFile = parts.get(redirectIndex + 1);
                parts = new ArrayList<>(parts.subList(0, redirectIndex));
            }

            if (parts.isEmpty()) {
                continue;
            }

            String command = parts.get(0);

            PrintWriter fileWriter = null;
            if (outputFile != null) {
                fileWriter = new PrintWriter(new FileOutputStream(outputFile, false));
            }

            try {
                if (command.equals("exit")) {
                    break;
                } else if (command.equals("echo")) {
                    String output = String.join(" ", parts.subList(1, parts.size()));
                    if (fileWriter != null) {
                        fileWriter.println(output);
                    } else {
                        System.out.println(output);
                    }
                } else if (command.equals("type")) {
                    if (parts.size() < 2) {
                        String output = "type: not found";
                        if (fileWriter != null) {
                            fileWriter.println(output);
                        } else {
                            System.out.println(output);
                        }
                    } else {
                        String arg = parts.get(1);
                        String output;

                        if (builtins.contains(arg)) {
                            output = arg + " is a shell builtin";
                        } else {
                            File executable = findExecutable(arg);

                            if (executable != null) {
                                output = arg + " is " + executable.getAbsolutePath();
                            } else {
                                output = arg + ": not found";
                            }
                        }

                        if (fileWriter != null) {
                            fileWriter.println(output);
                        } else {
                            System.out.println(output);
                        }
                    }
                } else if (command.equals("pwd")) {
                    String output = currentDir.getAbsolutePath();
                    if (fileWriter != null) {
                        fileWriter.println(output);
                    } else {
                        System.out.println(output);
                    }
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
                        String output = "cd: " + arg + ": No such file or directory";
                        if (fileWriter != null) {
                            fileWriter.println(output);
                        } else {
                            System.out.println(output);
                        }
                    }
                } else {
                    File executable = findExecutable(command);

                    if (executable != null) {
                        ProcessBuilder pb = new ProcessBuilder(parts);
                        pb.directory(currentDir);

                        if (fileWriter != null) {
                            pb.redirectOutput(ProcessBuilder.Redirect.to(new File(outputFile)));
                            pb.redirectError(ProcessBuilder.Redirect.INHERIT);
                        } else {
                            pb.inheritIO();
                        }

                        Process process = pb.start();
                        process.waitFor();
                    } else {
                        String output = command + ": command not found";
                        if (fileWriter != null) {
                            fileWriter.println(output);
                        } else {
                            System.out.println(output);
                        }
                    }
                }
            } finally {
                if (fileWriter != null) {
                    fileWriter.close();
                }
            }
        }

        sc.close();
    }
}
