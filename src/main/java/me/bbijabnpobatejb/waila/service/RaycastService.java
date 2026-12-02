package me.bbijabnpobatejb.waila.service;

import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.modules.block.BlockModule;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.util.TargetUtil;
import lombok.val;
import me.bbijabnpobatejb.waila.util.Owners;

import javax.annotation.Nullable;

/**
 * Service to handle raycasting logic to detect blocks in front of the player.
 */
public class RaycastService {

    public record RaycastResult(BlockType block, Ref<ChunkStore> blockRef) {
    }

    /**
     * Performs a raycast from the player's view.
     *
     * @param playerRef      The player reference.
     * @param world          The world the player is in.
     * @param maxDistance    Maximum distance to check.
     * @param commandBuffer
     * @return RaycastResult containing the block type, or null if nothing hit.
     */
    @Nullable
    public static RaycastResult getTarget(PlayerRef playerRef, World world, double maxDistance, CommandBuffer<EntityStore> commandBuffer) {
        if (!playerRef.isValid()) return null;
        val reference = playerRef.getReference();
        if (reference == null) return null;
        val hitBlockPos = TargetUtil.getTargetBlock(reference, maxDistance, commandBuffer);
        if (hitBlockPos == null) {
            return null;
        }

        int x = hitBlockPos.x;
        int y = hitBlockPos.y;
        int z = hitBlockPos.z;
        val chunkStore = world.getChunkStore();
        val sectionRef = chunkStore.getChunkSectionReferenceAtBlock(x, y, z);
        if (sectionRef == null || !sectionRef.isValid()) return null;

        val store = chunkStore.getStore();
        val blockSection = store.getComponent(sectionRef, BlockSection.getComponentType());
        if (blockSection == null) return null;

        int blockId = blockSection.get(ChunkUtil.localCoordinate(x), ChunkUtil.localCoordinate(y), ChunkUtil.localCoordinate(z));
        val blockType = BlockType.getAssetMap().getAsset(blockId);
        if (blockType == null) return null;

        val blockRef = BlockModule.getBlockEntity(store, sectionRef, x, y, z);
        return new RaycastResult(blockType, blockRef);
    }

    public static String getModSource(String blockId) {
        val identifier = Owners.blockOwner(blockId);
        if (identifier == null) {
            return "";
        }
        return identifier.getName();
    }
}