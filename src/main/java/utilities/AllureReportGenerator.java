package utilities;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public final class AllureReportGenerator {

    private static final String ALLURE_VERSION = "2.32.0";
    private static final String DOWNLOAD_URL =
            "https://repo.maven.apache.org/maven2/io/qameta/allure/allure-commandline/"
                    + ALLURE_VERSION + "/allure-commandline-" + ALLURE_VERSION + ".zip";

    private AllureReportGenerator() {
    }

    public static Path projectRoot() {
        Path current = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        while (current != null) {
            if (Files.exists(current.resolve("pom.xml"))) {
                return current;
            }
            current = current.getParent();
        }
        return Path.of(System.getProperty("user.dir")).toAbsolutePath();
    }

    public static Path resultsDirectory() {
        return projectRoot().resolve("target").resolve("allure-results");
    }

    public static Path reportFile() {
        return projectRoot().resolve("reports").resolve("AllureReport.html");
    }

    public static void clearPreviousResults() {
        Path results = resultsDirectory();
        if (!Files.exists(results)) {
            return;
        }
        try (Stream<Path> files = Files.walk(results)) {
            files.sorted(Comparator.reverseOrder())
                    .filter(path -> !path.equals(results))
                    .forEach(AllureReportGenerator::deleteQuietly);
        } catch (IOException ignored) {
            // A leftover result file should not stop the next run.
        }
    }

    public static Path generate() {
        Path results = resultsDirectory();
        if (!Files.isDirectory(results)) {
            throw new IllegalStateException("Allure results were not found: " + results);
        }
        try {
            Path allureBinary = ensureAllureInstalled();
            Path outputDirectory = projectRoot().resolve("target").resolve("allure-single-report");
            runGenerate(allureBinary, results, outputDirectory);
            Path generated = outputDirectory.resolve("index.html");
            if (!Files.exists(generated)) {
                throw new IllegalStateException("Allure did not create the report file.");
            }
            Files.createDirectories(reportFile().getParent());
            Files.copy(generated, reportFile(), StandardCopyOption.REPLACE_EXISTING);
            return reportFile();
        } catch (IOException | InterruptedException exception) {
            throw new IllegalStateException("Unable to generate the Allure report.", exception);
        }
    }

    private static Path ensureAllureInstalled() throws IOException, InterruptedException {
        Path installDirectory = projectRoot().resolve(".allure").resolve("allure-" + ALLURE_VERSION);
        Path binary = allureBinary(installDirectory);
        if (Files.exists(binary)) {
            return binary;
        }
        Files.createDirectories(installDirectory.getParent());
        Path zipFile = Files.createTempFile("allure-commandline-", ".zip");
        try (InputStream input = URI.create(DOWNLOAD_URL).toURL().openStream()) {
            Files.copy(input, zipFile, StandardCopyOption.REPLACE_EXISTING);
        }
        unzip(zipFile, installDirectory.getParent());
        Files.deleteIfExists(zipFile);
        if (!isWindows()) {
            binary.toFile().setExecutable(true);
        }
        if (!Files.exists(binary)) {
            throw new IllegalStateException("Allure command line was not installed: " + binary);
        }
        return binary;
    }

    private static void runGenerate(Path allureBinary, Path results, Path outputDirectory)
            throws IOException, InterruptedException {
        List<String> command = new ArrayList<>();
        if (isWindows()) {
            command.add("cmd");
            command.add("/c");
        }
        command.add(allureBinary.toString());
        command.add("generate");
        command.add("--single-file");
        command.add("--clean");
        command.add("-o");
        command.add(outputDirectory.toString());
        command.add(results.toString());

        Process process = new ProcessBuilder(command)
                .directory(projectRoot().toFile())
                .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start();
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new IllegalStateException("Allure report generation failed with exit code " + exitCode);
        }
    }

    private static Path allureBinary(Path installDirectory) {
        String fileName = isWindows() ? "allure.bat" : "allure";
        return installDirectory.resolve("bin").resolve(fileName);
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }

    private static void unzip(Path zipFile, Path destination) throws IOException {
        Files.createDirectories(destination);
        try (ZipInputStream zip = new ZipInputStream(Files.newInputStream(zipFile))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                Path target = destination.resolve(entry.getName()).normalize();
                if (!target.startsWith(destination)) {
                    throw new IOException("Invalid zip entry: " + entry.getName());
                }
                if (entry.isDirectory()) {
                    Files.createDirectories(target);
                } else {
                    Files.createDirectories(target.getParent());
                    Files.copy(zip, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    private static void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // Ignore files that are still locked.
        }
    }
}
