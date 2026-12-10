package dev.portfolio.proxy;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import net.kyori.adventure.text.Component;

import java.util.List;
import java.util.Optional;

/**
 * {@code /lobby} — connect the executing player to the configured lobby backend.
 */
public final class LobbyCommand implements SimpleCommand {

    private final ProxyServer proxy;
    private final BackendRegistry backends;

    public LobbyCommand(ProxyServer proxy, BackendRegistry backends) {
        this.proxy = proxy;
        this.backends = backends;
    }

    @Override
    public void execute(Invocation invocation) {
        CommandSource source = invocation.source();
        if (!(source instanceof Player player)) {
            source.sendMessage(Component.text("Only a player can be moved to the lobby."));
            return;
        }

        String targetName = backends.lobbyServerName();
        Optional<RegisteredServer> target = proxy.getServer(targetName);
        if (target.isEmpty()) {
            player.sendMessage(Component.text(
                    "Lobby server '" + targetName + "' is not registered in velocity.toml."));
            return;
        }

        boolean alreadyThere = player.getCurrentServer()
                .map(connection -> connection.getServerInfo().getName().equalsIgnoreCase(targetName))
                .orElse(false);
        if (alreadyThere) {
            player.sendMessage(Component.text("You are already connected to " + targetName + "."));
            return;
        }

        player.sendMessage(Component.text("Connecting to " + targetName + "..."));
        player.createConnectionRequest(target.get()).connect().whenComplete((result, error) -> {
            if (error != null) {
                player.sendMessage(Component.text("Could not connect to " + targetName + ": " + error.getMessage()));
                return;
            }
            if (!result.isSuccessful()) {
                player.sendMessage(Component.text(
                        "Could not connect to " + targetName + ": " + result.getStatus()));
            }
        });
    }

    @Override
    public List<String> suggest(Invocation invocation) {
        return List.of();
    }
}
