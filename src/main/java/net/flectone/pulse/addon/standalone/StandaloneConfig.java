package net.flectone.pulse.addon.standalone;

import net.flectone.pulse.model.value.Destination;

public record StandaloneConfig(
        boolean enable,
        Destination destination
) {
}
