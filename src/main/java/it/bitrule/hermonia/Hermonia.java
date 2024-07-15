package it.bitrule.hermonia;

import cn.nukkit.plugin.PluginBase;
import it.bitrule.hermonia.command.tag.TagUnlockArgument;
import it.bitrule.hermonia.command.tag.TagsDefaultArgumentHandler;
import it.bitrule.hermonia.listener.PlayerChatListener;
import it.bitrule.hermonia.listener.PlayerJoinListener;
import it.bitrule.hermonia.listener.PlayerQuitListener;
import it.bitrule.hermonia.model.ProfileModel;
import it.bitrule.hermonia.registry.TagRegistry;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.plorex.commands.abstraction.MainCommand;
import it.bitrule.plorex.commands.abstraction.argument.spec.ArgumentSpec;
import it.bitrule.plorex.commands.util.Predicates;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;



public final class Hermonia extends PluginBase {

    private static @Nullable Hermonia instance = null;

    public static @NonNull Hermonia getInstance() {
        if (instance == null) {
            throw new IllegalStateException("Hermonia has not been initialized yet");
        }

        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;

        Miwiklark.addRepository(
                ProfileModel.class,
                "hermonia",
                "profiles"
        );

        TagRegistry.getInstance().loadAll();

        this.getServer().getPluginManager().registerEvents(new PlayerJoinListener(), this);
        this.getServer().getPluginManager().registerEvents(new PlayerChatListener(), this);
        this.getServer().getPluginManager().registerEvents(new PlayerQuitListener(), this);

        MainCommand tagsCommand = new MainCommand(
                "tags",
                "Manage your tags",
                new String[]{"prefix"},
                ArgumentSpec.of(
                        "/tags help",
                        Predicates.not(0)
                )
        );
        tagsCommand.registerArgument(new TagUnlockArgument());
        tagsCommand.setDefaultHandler(TagsDefaultArgumentHandler.create());
        tagsCommand.injectSuggestions();

        this.getServer().getCommandMap().register("hermonia", tagsCommand);
//        this.getServer().getCommandMap().register("freeprefix", new FreePrefixCommand("freeprefix", "Unlock the free prefix"));
    }
}