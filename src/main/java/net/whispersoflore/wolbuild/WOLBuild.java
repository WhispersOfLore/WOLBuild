package net.whispersoflore.wolbuild;

import net.whispersoflore.wolbuild.core.PluginContext;
import net.whispersoflore.wolbuild.plugin.WOLBuildBootstrap;
import net.whispersoflore.wolbuild.plugin.WolBuildCommand;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * WOLBuild's Paper entry point. Deliberately thin: every actual lifecycle,
 * configuration, module, and integration decision lives in
 * {@link WOLBuildBootstrap} so it can be unit-tested without a live server
 * (docs/ARCHITECTURE.md "Plugin Layer": "handles communication between
 * Minecraft events and WOLBuild systems").
 */
public final class WOLBuild extends JavaPlugin implements PluginContext {

    private WOLBuildBootstrap bootstrap;

    @Override
    public void onEnable() {
        bootstrap = new WOLBuildBootstrap(this);
        bootstrap.enable();

        PluginCommand command = getCommand("wolbuild");
        if (command != null) {
            WolBuildCommand executor = new WolBuildCommand(bootstrap, getName(), getVersion());
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        } else {
            getLogger().warning("The 'wolbuild' command is not registered; check plugin.yml.");
        }
    }

    @Override
    public void onDisable() {
        if (bootstrap != null) {
            bootstrap.disable();
        }
    }

    @Override
    public String getVersion() {
        return getPluginMeta().getVersion();
    }
}
