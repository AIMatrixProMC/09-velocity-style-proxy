package dev.portfolio.proxy;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import net.kyori.adventure.text.Component;

import java.util.Comparator;
import java.util.List;

/**
 * {@code /proxyinfo} — show every backend Velocity knows about and its player count.
 */
public final class ProxyInfoCommand implements SimpleCommand {

    private final ProxyServer proxy;
    private final BackendRegistry backends;

    public ProxyInfoCommand(ProxyServer proxy, BackendRegistry backends) {
        this.proxy = proxy;
        this.backends = backends;
    }

    @Override
    public void execute(Invocation invocation) {
        CommandSource source = invocation.source();
        List<RegisteredServer> servers = proxy.getAllServers().stream()
                .sorted(Comparator.comparing(server -> server.getServerInfo().getName()))
                .toList();

        source.sendMessage(Component.text("Registered backend servers (" + servers.size() + "):"));
        if (servers.isEmpty()) {
            source.sendMessage(Component.text("  none - add [servers] entries to velocity.toml"));
            return;
        }

        for (RegisteredServer server : servers) {
            String name = server.getServerInfo().getName();
            String marker = name.equalsIgnoreCase(backends.lobbyServerName()) ? " [lobby]" : "";
            source.sendMessage(Component.text("  - " + name + marker
                    + " | " + server.getPlayersConnected().size() + " player(s)"
                    + " | " + server.getServerInfo().getAddress()));
        }
    }

    @Override
    public List<String> suggest(Invocation invocation) {
        return List.of();
    }
}
