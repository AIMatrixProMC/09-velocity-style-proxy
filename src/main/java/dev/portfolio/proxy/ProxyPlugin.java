package dev.portfolio.proxy;

import com.google.inject.Inject;
import com.velocitypowered.api.command.CommandMeta;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;

import java.nio.file.Path;

/**
 * Entry point for the starter proxy plugin.
 *
 * <p>The plugin does not implement the Minecraft protocol itself: Velocity owns the
 * listener, handshake and forwarding. This class demonstrates the plugin lifecycle
 * plus the two commands that are useful while wiring a proxy fleet.</p>
 */
@Plugin(
        id = "portfoliolobby",
        name = "Portfolio Lobby",
        version = "1.0.0",
        description = "Starter Velocity proxy plugin: /lobby and /proxyinfo",
        authors = {"Portfolio"}
)
public final class ProxyPlugin {

    private final ProxyServer proxy;
    private final Logger logger;
    private final Path dataDirectory;
    private BackendRegistry backends;

    @Inject
    public ProxyPlugin(ProxyServer proxy, Logger logger, @DataDirectory Path dataDirectory) {
        this.proxy = proxy;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
    }

    @Subscribe
    public void onProxyInitialize(ProxyInitializeEvent event) {
        this.backends = BackendRegistry.load(dataDirectory, logger);

        CommandMeta lobbyMeta = proxy.getCommandManager().metaBuilder("lobby").build();
        CommandMeta proxyInfoMeta = proxy.getCommandManager().metaBuilder("proxyinfo").build();

        proxy.getCommandManager().register(lobbyMeta, new LobbyCommand(proxy, backends));
        proxy.getCommandManager().register(proxyInfoMeta, new ProxyInfoCommand(proxy, backends));

        logger.info("Portfolio proxy plugin enabled. Lobby backend: {}", backends.lobbyServerName());
        logger.info("Registered backend servers visible to the proxy: {}", proxy.getAllServers().size());
    }
}
