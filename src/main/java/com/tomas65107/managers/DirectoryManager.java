package com.tomas65107.managers;

import net.neoforged.fml.loading.FMLEnvironment;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class DirectoryManager {
    public static String CLEARCHECK_DIR;
    public static boolean IS_SANDBOXED;

    public static void setup() {
        IS_SANDBOXED = isSandboxed();
        CLEARCHECK_DIR = prepareDirectory();
    }


    /// called at client init
    private static String prepareDirectory() {
        try {
            Path basePath = null;

            if (FMLEnvironment.dist.isClient()) {
                String os = System.getProperty("os.name").toLowerCase();

                if (IS_SANDBOXED) {

                    if (os.contains("win")) {
                        String appData = System.getenv("APPDATA");
                        basePath = Paths.get(appData);

                    } else if (os.contains("mac")) {
                        basePath = Paths.get(System.getProperty("user.home"), "Library", "Application Support");
                    } else {
                        String xdgConfigHome = System.getenv("XDG_CONFIG_HOME");

                        if (xdgConfigHome != null && !xdgConfigHome.isBlank()) {
                            basePath = Paths.get(xdgConfigHome);
                        } else {
                            basePath = Paths.get(System.getProperty("user.home"), ".config");
                        }
                    }

                } else {

                    String username = System.getProperty("user.name");
                    Path[] candidates;

                    if (os.contains("win")) {
                        candidates = new Path[]{
                                Paths.get("C:/Users", username, "AppData/Roaming"),
                                Paths.get("D:/Users", username, "AppData/Roaming"),
                                Paths.get("C:/Users", System.getenv("USERNAME"), "AppData/Roaming"),
                                Paths.get("C:/Users", Paths.get(System.getenv("USERPROFILE")).getFileName().toString(), "AppData/Roaming"),
                                Paths.get("D:/Users", System.getenv("USERNAME"), "AppData/Roaming"),
                                Paths.get("D:/Users", Paths.get(System.getenv("USERPROFILE")).getFileName().toString(), "AppData/Roaming"),
                        };

                    } else if (os.contains("mac")) {
                        candidates = new Path[]{
                                Paths.get("/Users", username, "Library/Application Support")
                        };

                    } else {
                        candidates = new Path[]{
                                Paths.get("/home", username, ".config")
                        };

                    }

                    for (Path path : candidates) {
                        if (Files.isDirectory(path)) {
                            basePath = path;
                            break;
                        }
                    }
                }

            } else {
                basePath = Paths.get(System.getProperty("user.dir")); // server side
            }

            if (basePath == null) throw new RuntimeException("Could not locate the user's configuration directory.");
            if (!Files.isWritable(basePath)) throw new RuntimeException("User's configuration directory is unwritable to.");

            Path modDir = basePath.resolve("clearcheck");

            if (!IS_SANDBOXED) Files.createDirectories(modDir); //if instance is sandboxed, create the folder only if user chooses to continue with limited access  creation in sandbox is done at SandboxWarningScreen.java

            return modDir.toString();

        } catch (Exception e) {
            throw new RuntimeException("Failed while initializing Clearcheck core services", e);
        }
    }

    private static boolean isSandboxed() {
        String value = System.getenv("INSIDE_MODRINTH_SANDBOX");

        return value != null && !value.isBlank();
    }
}