package net.winepicfin.extrabiomes.item;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.winepicfin.extrabiomes.ExtraBiomes;

import java.util.function.Supplier;

public enum ModItemMaterials implements ArmorMaterial {
    FROG("frog",30, new int[]{2,6,5,2}, 15, SoundEvents.SLIME_BLOCK_PLACE,0f,0f,()->Ingredient.of(ModItems.FROGS_LEGS.get()));
    private final String name;
    private final int durabilityMultiplier;
    private final int[]protectionAmount;
    private final int enchantmentValue;
    private final SoundEvent equipSound;
    private final float toughness;
    private final float knockbackResistance;
    private final Supplier<Ingredient> repairIngredient;
    private static final int[] BASE_DURABILITY= {11,16,16,13};

    ModItemMaterials(String name, int durabilityMultiplier, int[] protectionAmount, int enchantmentValue, SoundEvent equipSound, float toughness, float knockbackResistance, Supplier<Ingredient> repairIngredient) {
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.protectionAmount = protectionAmount;
        this.enchantmentValue = enchantmentValue;
        this.equipSound = equipSound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
        this.repairIngredient = repairIngredient;
    }

    // The arrays run head to feet; EquipmentSlot indexes run feet to head.
    private static int headFirstIndex(EquipmentSlot slot) {
        return 3 - slot.getIndex();
    }

    @Override
    public int getDurabilityForSlot(EquipmentSlot pSlot) {
        return BASE_DURABILITY[headFirstIndex(pSlot) * this.durabilityMultiplier];
    }

    @Override
    public int getDefenseForSlot(EquipmentSlot pSlot) {
        return this.protectionAmount[headFirstIndex(pSlot)];
    }

    @Override
    public int getEnchantmentValue() {
        return enchantmentValue;
    }

    @Override
    public SoundEvent getEquipSound() {
        return this.equipSound;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return this.repairIngredient.get();
    }

    @Override
    public String getName() {
        return ExtraBiomes.MOD_ID + ":" +this.name;
    }

    @Override
    public float getToughness() {
        return this.toughness;
    }

    @Override
    public float getKnockbackResistance() {
        return this.knockbackResistance;
    }
}
