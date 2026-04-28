package com.venned.customCosmetics.build;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class PlayerData {

    private final UUID uuid;
    private ItemStack head, chest, legs, boots, offhand;

    boolean headFake;
    boolean chestFake;
    boolean legsFake;
    boolean bootsFake;
    boolean offhandFake;

    public PlayerData(UUID uuid) {
        this.uuid = uuid;

        this.head = new ItemStack(Material.AIR);
        this.chest = new ItemStack(Material.AIR);
        this.legs = new ItemStack(Material.AIR);
        this.boots = new ItemStack(Material.AIR);
        this.offhand = new ItemStack(Material.AIR);

        bootsFake = false;
        headFake = false;
        chestFake = false;
        legsFake = false;
        bootsFake = false;
        offhandFake = false;

    }


    private boolean dirty = false;

    public void markDirty() {
        this.dirty = true;
    }

    public boolean isDirty() {
        return dirty;
    }

    public void clearDirty() {
        this.dirty = false;
    }


    public UUID getUuid() { return uuid; }
    public ItemStack getHead() { return head; }
    public ItemStack getChest() { return chest; }
    public ItemStack getLegs() { return legs; }
    public ItemStack getBoots() { return boots; }

    public ItemStack getOffhand() {return offhand;}

    public boolean getHeadFake() { return headFake; }
    public boolean getChestFake() { return chestFake; }
    public boolean getLegsFake() { return legsFake; }
    public boolean getBootsFake() { return bootsFake; }
    public boolean getOffhandFake() { return offhandFake; }


    public void setOffhand(ItemStack offhand) {this.offhand = offhand;}


    public void setOffhandFake(boolean offhandFake) {this.offhandFake = offhandFake;}

    public void setHeadFake(boolean headFake) { this.headFake = headFake; }
    public void setChestFake(boolean chestFake) { this.chestFake = chestFake; }
    public void setLegsFake(boolean legsFake) { this.legsFake = legsFake; }
    public void setBootsFake(boolean bootsFake) { this.bootsFake = bootsFake; }

    public void setHead(ItemStack head) { this.head = head; }
    public void setChest(ItemStack chest) { this.chest = chest; }
    public void setLegs(ItemStack legs) { this.legs = legs; }
    public void setBoots(ItemStack boots) { this.boots = boots; }
}
