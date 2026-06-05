package dev.VFF.balancedflight.content.gyroscope;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import dev.VFF.balancedflight.registry.BlockEntityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.*;
import java.util.stream.Collectors;

public class AethericGyroscopeBlockEntity extends KineticBlockEntity {

    private static final int TICK_INTERVAL = 20;
    private final Set<UUID> managedPlayers = new HashSet<>();
    private int tickCounter = 0;

    public AethericGyroscopeBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityRegistry.AETHERIC_GYROSCOPE.get(), pos, state);
    }

    @Override
    public float calculateStressApplied() {
        return 8f;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide()) return;
        if (++tickCounter % TICK_INTERVAL != 0) return;
        updateFlightArea();
    }

    private void updateFlightArea() {
        float rpm = Math.abs(this.getSpeed());

        if (rpm < 1f) {
            revokeAllFlight();
            return;
        }

        int radius = (int) Math.min(rpm, 256);
        AABB zone = new AABB(this.worldPosition).inflate(radius);
        List<Player> inZone = level.getEntitiesOfClass(Player.class, zone);

        Set<UUID> inZoneIds = inZone.stream()
            .map(Entity::getUUID)
            .collect(Collectors.toSet());

        for (Player player : inZone) {
            if (player.isCreative() || player.isSpectator()) continue;
            if (managedPlayers.contains(player.getUUID())) continue;
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
            managedPlayers.add(player.getUUID());
            level.playSound(null, worldPosition,
                net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE,
                net.minecraft.sounds.SoundSource.BLOCKS, 0.7f, 1.4f);
        }

        Set<UUID> departed = new HashSet<>(managedPlayers);
        departed.removeAll(inZoneIds);
        for (UUID id : departed) {
            revokeFlightFor(id);
            managedPlayers.remove(id);
        }
    }

    private void revokeFlightFor(UUID id) {
        Player player = level.getPlayerByUUID(id);
        if (player != null && !player.isCreative()) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }
    }

    private void revokeAllFlight() {
        managedPlayers.forEach(this::revokeFlightFor);
        managedPlayers.clear();
    }

    @Override
    public void remove() {
        if (level != null && !level.isClientSide()) revokeAllFlight();
        super.remove();
    }

    @Override
    protected void write(CompoundTag tag, boolean clientPacket) {
        super.write(tag, clientPacket);
        ListTag list = new ListTag();
        for (UUID id : managedPlayers) {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("UUID", id);
            list.add(entry);
        }
        tag.put("ManagedPlayers", list);
    }

    @Override
    protected void read(CompoundTag tag, boolean clientPacket) {
        super.read(tag, clientPacket);
        managedPlayers.clear();
        if (!tag.contains("ManagedPlayers")) return;
        ListTag list = tag.getList("ManagedPlayers", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            managedPlayers.add(list.getCompound(i).getUUID("UUID"));
        }
    }
}