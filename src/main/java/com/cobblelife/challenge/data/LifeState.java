package com.cobblelife.challenge.data;

import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Datos por UUID guardados en el mundo (data/cobblemon_life_challenge.dat). */
public class LifeState extends PersistentState {
    public static final String KEY = "cobblemon_life_challenge";
    public static final Type<LifeState> TYPE = new Type<>(LifeState::new, LifeState::fromNbt, DataFixTypes.LEVEL);

    private final Map<UUID, PlayerLife> players = new HashMap<>();
    private final Map<UUID, String> names = new HashMap<>();

    public static LifeState get(MinecraftServer server) {
        PersistentStateManager m = server.getWorld(World.OVERWORLD).getPersistentStateManager();
        return m.getOrCreate(TYPE, KEY);
    }

    public PlayerLife of(UUID id) { return players.computeIfAbsent(id, k -> new PlayerLife()); }

    public void rememberName(UUID id, String name) {
        if (!name.equals(names.put(id, name))) markDirty();
    }

    public static LifeState fromNbt(NbtCompound root, RegistryWrapper.WrapperLookup lookup) {
        LifeState s = new LifeState();
        NbtCompound all = root.getCompound("players");
        for (String key : all.getKeys()) {
            UUID id;
            try { id = UUID.fromString(key); } catch (IllegalArgumentException e) { continue; }
            NbtCompound t = all.getCompound(key);
            PlayerLife p = new PlayerLife();
            p.lives = t.contains("lives") ? PlayerLife.clamp(t.getInt("lives")) : PlayerLife.MAX_LIVES;
            Region.parse(t.getString("region")).ifPresent(r -> p.region = r);
            NbtList list = t.getList("completed", NbtElement.STRING_TYPE);
            for (int i = 0; i < list.size(); i++) Region.parse(list.getString(i)).ifPresent(p.completed::add);
            s.players.put(id, p);
            if (t.contains("name")) s.names.put(id, t.getString("name"));
        }
        return s;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound root, RegistryWrapper.WrapperLookup lookup) {
        NbtCompound all = new NbtCompound();
        for (Map.Entry<UUID, PlayerLife> e : players.entrySet()) {
            NbtCompound t = new NbtCompound();
            PlayerLife p = e.getValue();
            t.putString("uuid", e.getKey().toString());
            if (names.containsKey(e.getKey())) t.putString("name", names.get(e.getKey()));
            t.putInt("lives", p.lives);
            t.putString("region", p.region.name());
            NbtList list = new NbtList();
            for (Region r : p.completed) list.add(NbtString.of(r.name()));
            t.put("completed", list);
            all.put(e.getKey().toString(), t);
        }
        root.put("players", all);
        return root;
    }
}
