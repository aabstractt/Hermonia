package it.bitrule.hermonia;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.network.protocol.LevelEventPacket;
import cn.nukkit.plugin.PluginBase;
import cn.nukkit.scheduler.TaskHandler;
import cn.nukkit.utils.BossBarColor;
import cn.nukkit.utils.DummyBossBar;
import cn.nukkit.utils.TextFormat;
import com.denzelcode.form.FormAPI;
import it.bitrule.hermonia.command.GrantSubscriptionCommand;
import it.bitrule.hermonia.command.UngrantSubscriptionCommand;
import it.bitrule.hermonia.command.cosmetics.AddCoinsArgument;
import it.bitrule.hermonia.command.cosmetics.CosmeticDefaultArgumentHandler;
import it.bitrule.hermonia.command.cosmetics.GachaponArgument;
import it.bitrule.hermonia.command.cosmetics.SkinArgument;
import it.bitrule.hermonia.command.tag.TagUnlockArgument;
import it.bitrule.hermonia.command.tag.TagsDefaultArgumentHandler;
import it.bitrule.hermonia.listener.*;
import it.bitrule.hermonia.model.ProfileModel;
import it.bitrule.hermonia.registry.CosmeticRegistry;
import it.bitrule.hermonia.registry.TagRegistry;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.plorex.commands.abstraction.MainCommand;
import it.bitrule.plorex.commands.abstraction.argument.spec.ArgumentSpec;
import it.bitrule.plorex.commands.util.Predicates;
import it.bitrule.stray.common.utils.date.DateUtils;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class Hermonia extends PluginBase {

    public static long CUSTOM_PREFIX_COUNTDOWN = -1L;

    private static final int MAX_TICKS = 40;

    private static @Nullable Hermonia instance = null;

    public static @NonNull Hermonia getInstance() {
        if (instance == null) {
            throw new IllegalStateException("Hermonia has not been initialized yet");
        }

        return instance;
    }

    private final @NonNull Map<String, AtomicInteger> bossbarAnimations = new ConcurrentHashMap<>();

    @Override
    public void onEnable() {
        CUSTOM_PREFIX_COUNTDOWN = DateUtils.parseFromInput("10d");

        this.saveResource("config.yml");

        this.saveDefaultConfig();

        instance = this;

        Miwiklark.addRepository(
                ProfileModel.class,
                "hermonia",
                "profiles"
        );

        CosmeticRegistry.getInstance().loadAll();
        TagRegistry.getInstance().loadAll();

        this.getServer().getPluginManager().registerEvents(new PlayerJoinListener(), this);
        this.getServer().getPluginManager().registerEvents(new PlayerChatListener(), this);
        this.getServer().getPluginManager().registerEvents(new PlayerQuitListener(), this);
        this.getServer().getPluginManager().registerEvents(new ChunkLoadListener(), this);
        this.getServer().getPluginManager().registerEvents(new WeatherChangeListener(), this);

        this.getServer().getPluginManager().registerEvents(new PlayerHasSubscriptionListener(), this);
        this.getServer().getPluginManager().registerEvents(new SimpleFormButtonClickListener(), this);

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

        MainCommand cosmeticCommand = new MainCommand(
                "cosmetic",
                "Manage your cosmetics",
                new String[]{"cosmetics"},
                ArgumentSpec.of(
                        "/cosmetic help",
                        Predicates.not(0)
                )
        );
        cosmeticCommand.registerArgument(new AddCoinsArgument());
        cosmeticCommand.registerArgument(new GachaponArgument());
        cosmeticCommand.registerArgument(new SkinArgument());
        cosmeticCommand.setDefaultHandler(new CosmeticDefaultArgumentHandler());
        cosmeticCommand.injectSuggestions();

        this.getServer().getCommandMap().registerAll(
                "hermonia", List.of(cosmeticCommand, new GrantSubscriptionCommand(), new UngrantSubscriptionCommand())
        );

        FormAPI.init(this);

        this.getServer().getScheduler().scheduleRepeatingTask(
                this,
                () -> {
                    for (Player player : this.getServer().getOnlinePlayers().values()) {
                        player.dataPacket(new LevelEventPacket() {{
                            evid = LevelEventPacket.EVENT_START_RAIN;
                            data = 10000;
                        }});
                    }
                },
                20,
                true
        );

//        this.getServer().getCommandMap().register("freeprefix", new FreePrefixCommand("freeprefix", "Unlock the free prefix"));
    }

    public void animateBossbar(@NonNull Player player, @NonNull String text) {
        DummyBossBar dummyBossBar = player.getDummyBossBars().values()
                .stream().findFirst()
                .orElse(null);
        if (dummyBossBar == null) {
            dummyBossBar = new DummyBossBar.Builder(player)
                    .color(BossBarColor.YELLOW)
                    .build();
            player.createBossBar(dummyBossBar);
        }

        dummyBossBar.setLength(100);
        dummyBossBar.setText(TextFormat.colorize(text));

        AtomicInteger currentTicks = this.bossbarAnimations.getOrDefault(player.getLoginChainData().getXUID(), new AtomicInteger(0));
        currentTicks.set(0);

        if (this.bossbarAnimations.containsKey(player.getLoginChainData().getXUID())) return;

        AtomicReference<TaskHandler> taskHandler = new AtomicReference<>();
        DummyBossBar finalDummyBossBar = dummyBossBar;
        taskHandler.set(Server.getInstance().getScheduler().scheduleRepeatingTask(
                () -> {
                    if (!player.isOnline()) {
                        taskHandler.get().cancel();

                        return;
                    }

                    if (currentTicks.incrementAndGet() <= MAX_TICKS) {
                        finalDummyBossBar.setLength(100 - ((float) (currentTicks.get() * 100) / MAX_TICKS));

                        return;
                    }

                    player.removeBossBar(finalDummyBossBar.getBossBarId());
                    taskHandler.get().cancel();

                    this.bossbarAnimations.remove(player.getLoginChainData().getXUID());
                },
                1,
                true
        ));
    }
}