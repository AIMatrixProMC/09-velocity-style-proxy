package dev.portfolio.proxy;

import org.slf4j.Logger;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Reads the plugin's small properties file.
 *
 * <p>Velocity itself owns the authoritative server list ({@code velocity.toml}).
 * This registry only records which configured server should be treated as the
 * lobby, so operators can rename it without rebuilding the plugin.</p>
 */
public final class BackendRegistry {

    private static final String DEFAULT_LOBBY = "lobby";
    private static final String DEFAULT_CONFIG = """
            # Name of the backend server in velocity.toml that /lobby connects to.
            lobby-server=lobby
            """;

    private final String lobbyServerName;

    private BackendRegistry(String lobbyServerName) {
        this.lobbyServerName = lobbyServerName;
    }

    public static BackendRegistry load(Path dataDirectory, Logger logger) {
        Path configFile = dataDirectory.resolve("config.properties");
        try {
            Files.createDirectories(dataDirectory);
            if (Files.notExists(configFile)) {
                Files.writeString(configFile, DEFAULT_CONFIG, StandardCharsets.UTF_8);
                logger.info("Wrote default plugin config to {}", configFile);
            }

            Properties properties = new Properties();
            try (Reader reader = Files.newBufferedReader(configFile, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }

            String lobby = properties.getProperty("lobby-server", DEFAULT_LOBBY).trim();
            if (lobby.isEmpty()) {
                lobby = DEFAULT_LOBBY;
            }
            return new BackendRegistry(lobby);
        } catch (IOException exception) {
            logger.warn("Could not read {}; falling back to '{}'", configFile, DEFAULT_LOBBY, exception);
            return new BackendRegistry(DEFAULT_LOBBY);
        }
    }

    public String lobbyServerName() {
        return lobbyServerName;
    }
}
