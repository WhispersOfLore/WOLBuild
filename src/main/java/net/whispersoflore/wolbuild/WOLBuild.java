package net.whispersoflore.wolbuild;

import net.whispersoflore.wolbuild.core.PluginContext;
import net.whispersoflore.wolbuild.plugin.AssetsCommand;
import net.whispersoflore.wolbuild.plugin.BuildCommand;
import net.whispersoflore.wolbuild.plugin.ProjectCommand;
import net.whispersoflore.wolbuild.plugin.SchematicCommand;
import net.whispersoflore.wolbuild.plugin.WOLBuildBootstrap;
import net.whispersoflore.wolbuild.plugin.WeGoCommand;
import net.whispersoflore.wolbuild.plugin.WolBuildCommand;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.Plugin;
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

        WolBuildCommand wolbuild = new WolBuildCommand(bootstrap, getName(), getVersion());
        registerCommand("wolbuild", wolbuild, wolbuild);
        BuildCommand build = new BuildCommand(bootstrap);
        registerCommand("build", build, build);
        SchematicCommand schematic = new SchematicCommand(bootstrap);
        registerCommand("schematic", schematic, schematic);
        AssetsCommand assets = new AssetsCommand(bootstrap);
        registerCommand("assets", assets, assets);
        ProjectCommand project = new ProjectCommand(bootstrap);
        registerCommand("project", project, project);
        WeGoCommand wego = new WeGoCommand(bootstrap);
        registerCommand("wego", wego, wego);
    }

    private void registerCommand(String name, CommandExecutor executor, org.bukkit.command.TabCompleter tabCompleter) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().warning("The '" + name + "' command is not registered; check plugin.yml.");
            return;
        }
        command.setExecutor(executor);
        command.setTabCompleter(tabCompleter);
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

    @Override
    public Plugin asPlugin() {
        return this;
    }
}
