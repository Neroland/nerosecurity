package za.co.neroland.nerosecurity.menu.turret;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerosecurity.NeroSecurityCommon;
import za.co.neroland.nerosecurity.client.screen.turret.ClientTurretState;
import za.co.neroland.nerosecurity.menu.SnapshotMessages;
import za.co.neroland.nerosecurity.network.SecurityNetwork;
import za.co.neroland.nerosecurity.turret.TurretSettings;

/** The turret screen's payloads: its settings and the kinds of creature near it, and one intent to change them. */
public final class TurretPayloads {

    /** Most creature types near the turret offered for the target lists. */
    public static final int MAX_NEARBY = 16;

    private static boolean declared;

    private TurretPayloads() {
    }

    /** Declares the turret payloads with {@link SecurityNetwork}. Call once from network init. */
    public static void declare() {
        if (declared) {
            return;
        }
        declared = true;
        SecurityNetwork.clientbound(TurretSnapshot.TYPE, TurretSnapshot.STREAM_CODEC, ClientTurretState::accept);
        SecurityNetwork.serverbound(TurretConfigure.TYPE, TurretConfigure.STREAM_CODEC,
                TurretPayloadHandlers::handleConfigure);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(NeroSecurityCommon.MOD_ID, path);
    }

    /**
     * Server truth for the open turret screen. {@code nearby} holds entity type ids of creatures in range (never a
     * player, a count or a place), so the player can pick from what they see.
     */
    public record TurretSnapshot(BlockPos pos, TurretSettings settings, List<String> nearby, boolean serverEnabled,
            boolean targetsPlayers, boolean ok, @Nullable Component message) implements CustomPacketPayload {

        public static final Type<TurretSnapshot> TYPE = new Type<>(id("turret_snapshot"));
        public static final StreamCodec<RegistryFriendlyByteBuf, TurretSnapshot> STREAM_CODEC = StreamCodec.of(
                (buf, v) -> {
                    buf.writeBlockPos(v.pos);
                    v.settings.write(buf);
                    buf.writeVarInt(v.nearby.size());
                    v.nearby.forEach(type -> buf.writeUtf(type, TurretSettings.MAX_ID_CHARS));
                    buf.writeBoolean(v.serverEnabled);
                    buf.writeBoolean(v.targetsPlayers);
                    SnapshotMessages.write(buf, v.ok, v.message);
                },
                buf -> {
                    BlockPos pos = buf.readBlockPos();
                    TurretSettings settings = TurretSettings.read(buf);
                    int size = Math.max(0, Math.min(MAX_NEARBY, buf.readVarInt()));
                    List<String> nearby = new ArrayList<>(size);
                    for (int i = 0; i < size; i++) {
                        nearby.add(buf.readUtf(TurretSettings.MAX_ID_CHARS));
                    }
                    boolean serverEnabled = buf.readBoolean();
                    boolean targetsPlayers = buf.readBoolean();
                    boolean ok = SnapshotMessages.readOk(buf);
                    return new TurretSnapshot(pos, settings, nearby, serverEnabled, targetsPlayers, ok,
                            SnapshotMessages.readMessage(buf));
                });

        public TurretSnapshot {
            settings = settings == null ? TurretSettings.DEFAULT : settings;
            nearby = List.copyOf(nearby.subList(0, Math.min(MAX_NEARBY, nearby.size())));
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Set whether the turret is on and its two target lists. */
    public record TurretConfigure(BlockPos pos, TurretSettings settings) implements CustomPacketPayload {

        public static final Type<TurretConfigure> TYPE = new Type<>(id("turret_configure"));
        public static final StreamCodec<FriendlyByteBuf, TurretConfigure> STREAM_CODEC = StreamCodec.of(
                (buf, v) -> {
                    buf.writeBlockPos(v.pos);
                    v.settings.write(buf);
                },
                buf -> new TurretConfigure(buf.readBlockPos(), TurretSettings.read(buf)));

        public TurretConfigure {
            settings = settings == null ? TurretSettings.DEFAULT : settings;
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
