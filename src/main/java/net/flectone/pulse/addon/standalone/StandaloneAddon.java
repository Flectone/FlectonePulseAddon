package net.flectone.pulse.addon.standalone;

import net.flectone.pulse.AddonInitializer;
import net.flectone.pulse.FlectonePulse;
import net.flectone.pulse.annotation.Addon;
import net.flectone.pulse.annotation.Pulse;
import net.flectone.pulse.config.AddonConfig;
import net.flectone.pulse.config.AddonLocalization;
import net.flectone.pulse.constant.AddonFileTarget;
import net.flectone.pulse.constant.ModuleName;
import net.flectone.pulse.dispatcher.MessageDispatcher;
import net.flectone.pulse.listener.PulseListener;
import net.flectone.pulse.model.entity.FPlayer;
import net.flectone.pulse.model.event.EventMetadata;
import net.flectone.pulse.model.event.message.context.MessageContext;
import net.flectone.pulse.model.event.player.PlayerJoinEvent;
import net.flectone.pulse.model.value.Range;
import net.flectone.pulse.platform.registry.AddonConfigRegistry;
import net.flectone.pulse.platform.registry.ListenerRegistry;

import java.util.Map;

@Addon(
        id = "example_standalone",
        name = "ExampleStandalone",
        version = "1.0.0",
        authors = {"TheFaser"}
)
public class StandaloneAddon implements AddonInitializer, PulseListener {

    private AddonConfig<StandaloneConfig> config;
    private AddonLocalization<StandaloneLocalization> localization;
    private MessageDispatcher dispatcher;

    @Override
    public void onLoad(FlectonePulse flectonePulse) {
        AddonConfigRegistry configRegistry = flectonePulse.get(AddonConfigRegistry.class);

        config = configRegistry.registerResource(
                AddonFileTarget.MESSAGE,
                "example_standalone",
                StandaloneConfig.class,
                "config/message.yml"
        );

        localization = configRegistry.registerLocalizationResources(
                "example_standalone",
                StandaloneLocalization.class,
                Map.of(
                        "en_us", "localizations/en_us.yml",
                        "ru_ru", "localizations/ru_ru.yml"
                )
        );
    }

    @Override
    public void onEnable(FlectonePulse flectonePulse) {
        if (!config.get().enable()) return;

        dispatcher = flectonePulse.get(MessageDispatcher.class);
        flectonePulse.get(ListenerRegistry.class).register(this);
    }

    @Pulse
    public void onPlayerJoin(PlayerJoinEvent event) {
        FPlayer player = event.player();
        if (player.isUnknown() || player.isConsole()) return;

        dispatcher.dispatch(EventMetadata.builder()
                .filter(player)
                .range(Range.Type.PLAYER)
                .destination(config.get().destination())
                .messageContext(receiver -> MessageContext.builder()
                        .module(ModuleName.ADDON)
                        .sender(player)
                        .receiver(receiver)
                        .message(localization.get(receiver).format())
                        .build()
                )
                .build()
        );
    }

}
