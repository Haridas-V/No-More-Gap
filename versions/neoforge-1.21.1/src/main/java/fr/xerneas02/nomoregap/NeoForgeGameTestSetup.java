package fr.xerneas02.nomoregap;

import net.minecraft.commands.Commands;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.testframework.conf.FrameworkConfiguration;
import net.neoforged.testframework.impl.MutableTestFramework;

/** Boots the NeoForge test framework on game test server runs only. */
final class NeoForgeGameTestSetup {
    private NeoForgeGameTestSetup() {}

    static void setup(IEventBus modBus, ModContainer container) {
        MutableTestFramework framework = FrameworkConfiguration.builder(NoMoreGap.id("tests"))
                .build()
                .create();
        framework.init(modBus, container);
        NeoForge.EVENT_BUS.addListener((final RegisterCommandsEvent event) -> {
            final var node = Commands.literal("tests");
            framework.registerCommands(node);
            event.getDispatcher().register(node);
        });
    }
}
