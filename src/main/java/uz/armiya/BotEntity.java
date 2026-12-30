package uz.fightstick;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.block.Blocks;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.Entity;
import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.projectile.thrown.LingeringPotionEntity;
import net.minecraft.entity.projectile.thrown.SplashPotionEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class BotEntity extends HostileEntity {
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private enum Flight { NONE, CLIMB, DIVE }

    private final SimpleInventory bag = new SimpleInventory(36);
    private UUID owner;
    private int startDelay = 60, attackCd, rangedCharge, healCd, pearlCd = 60, potionCd = 100, webCd = 100;
    private int shieldOff, windCd, flightCd = 40, flightTime;
    private Flight flight = Flight.NONE;
    private int level = 1; // 0 oson, 1 o'rta, 2 qiyin
    private boolean styled; // to'plamdagi hamma narsa ishlatiladi
    private int slamTicks, skill = 1, strafeTicks, strafeDir = 1, jumpCd, escapeCd = 100;
    private boolean wemmbu, spearDive;
    private int cannonCd = 200, cannonTicks, dives;
    private Vec3d cannonMark;
    private final List<TntEntity> shells = new ArrayList<>();
    private Vec3d lastTarget = null, targetSpeed = Vec3d.ZERO;
    private int blockCd = 100, lavaCd = 120, cartCd = 100, crystalCd = 60, healPotionCd, fuse;
    private Entity bomb;
    private ItemStack handBeforeEating = null;
    private ItemStack chestBeforeElytra = null;

    public BotEntity(EntityType<? extends BotEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 0;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, 40.0)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.32)
                .add(EntityAttributes.ATTACK_DAMAGE, 1.0)
                .add(EntityAttributes.ATTACK_SPEED, 4.0)
                .add(EntityAttributes.FOLLOW_RANGE, 64.0);
    }

    public void setup(UUID ownerId, Fighter fighter, DefaultedList<ItemStack> loadout, int level) {
        this.owner = ownerId;
        this.skill = fighter.skill();
        this.level = level;
        this.styled = true;
        this.wemmbu = fighter.name().equals("Wemmbu");
        getAttributeInstance(EntityAttributes.MOVEMENT_SPEED)
                .setBaseValue((level == 0 ? 0.25 : level == 1 ? 0.29 : 0.32) + 0.005 * skill);
        getAttributeInstance(EntityAttributes.MAX_HEALTH).setBaseValue(fighter.health());
        setHealth((float) fighter.health());
        for (int i = 0; i < 36; i++) bag.setStack(i, loadout.get(i).copy());
        for (int i = 0; i < 4; i++) equipStack(ARMOR[i], loadout.get(36 + i).copy());
        equipStack(EquipmentSlot.OFFHAND, loadout.get(40).copy());
        prepareShield();
        setCustomName(Text.literal(fighter.name()));
        setCustomNameVisible(true);
        setPersistent();
    }

    /** Har bir jangchida qalqon bor: avval totemlar ishlatiladi, tugagach qalqon. */
    private void prepareShield() {
        int totem = find(st -> st.isOf(Items.TOTEM_OF_UNDYING));
        if (getOffHandStack().isOf(Items.SHIELD) && totem >= 0) {
            ItemStack shield = getOffHandStack();
            equipStack(EquipmentSlot.OFFHAND, bag.removeStack(totem));
            bag.addStack(shield);
        } else if (!getOffHandStack().isOf(Items.SHIELD) && find(st -> st.isOf(Items.SHIELD)) < 0) {
            bag.addStack(new ItemStack(Items.SHIELD));
        }
        refillOffhand();
    }

    public boolean isOwner(UUID id) {
        return id.equals(owner);
    }

    @Override
    public void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
    }

    // Botlardan hech narsa tushmaydi
    @Override
    public void dropEquipment(ServerWorld world, DamageSource source, boolean causedByPlayer) {
    }

    @Override
    public boolean handleFallDamage(double fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        if (source.getAttacker() instanceof BotEntity) return false;
        if (isBlocking() && source.getAttacker() instanceof PlayerEntity player
                && isAxe(player.getMainHandStack())) {
            clearActiveItem();
            shieldOff = 100;
        }
        return super.damage(world, source, amount);
    }

    // ---------------- Narsalarni topish ----------------

    private static String id(ItemStack stack) {
        return Registries.ITEM.getId(stack.getItem()).getPath();
    }

    private static boolean isSword(ItemStack s) { return !s.isEmpty() && id(s).endsWith("_sword"); }
    private static boolean isAxe(ItemStack s) { return !s.isEmpty() && id(s).endsWith("_axe"); }
    private static boolean isSpear(ItemStack s) { return !s.isEmpty() && id(s).endsWith("_spear"); }
    private static boolean isArrow(ItemStack s) {
        return s.isOf(Items.ARROW) || s.isOf(Items.SPECTRAL_ARROW) || s.isOf(Items.TIPPED_ARROW);
    }

    private int find(Predicate<ItemStack> test) {
        for (int i = 0; i < bag.size(); i++) {
            if (!bag.getStack(i).isEmpty() && test.test(bag.getStack(i))) return i;
        }
        return -1;
    }

    private boolean has(Predicate<ItemStack> test) {
        return test.test(getMainHandStack()) || find(test) >= 0;
    }

    /** Kerakli qurolni qo'lga oladi. */
    private boolean hold(Predicate<ItemStack> test) {
        if (!getMainHandStack().isEmpty() && test.test(getMainHandStack())) return true;
        int slot = find(test);
        if (slot < 0) return false;
        ItemStack old = getMainHandStack();
        equipStack(EquipmentSlot.MAINHAND, bag.getStack(slot));
        bag.setStack(slot, old);
        rangedCharge = 0;
        return true;
    }

    private void refillOffhand() {
        if (!getOffHandStack().isEmpty()) return;
        int slot = find(s -> s.isOf(Items.TOTEM_OF_UNDYING));
        if (slot < 0) slot = find(s -> s.isOf(Items.SHIELD));
        if (slot >= 0) equipStack(EquipmentSlot.OFFHAND, bag.removeStack(slot));
    }

    // ---------------- Jang ----------------

    @Override
    public void mobTick(ServerWorld world) {
        super.mobTick(world);
        if (attackCd > 0) attackCd--;
        if (healCd > 0) healCd--;
        if (pearlCd > 0) pearlCd--;
        if (potionCd > 0) potionCd--;
        if (webCd > 0) webCd--;
        if (shieldOff > 0) shieldOff--;
        if (windCd > 0) windCd--;
        if (flightCd > 0) flightCd--;
        refillOffhand();

        PlayerEntity target = owner == null ? null : world.getPlayerByUuid(owner);
        if (startDelay > 0) startDelay--;
        if (startDelay > 0 || Arena.frozen || target == null || !target.isAlive()
                || target.isCreative() || target.isSpectator()) {
            getNavigation().stop();
            setTarget(null);
            return;
        }
        setTarget(target);
        lookAtEntity(target, 30, 30);

        Vec3d now = new Vec3d(target.getX(), target.getY(), target.getZ());
        if (lastTarget != null) targetSpeed = now.subtract(lastTarget);
        lastTarget = now;

        double dist = distanceTo(target);
        if (finishEating()) {
            // Ovqat yeyayotganda orqaga chekinadi
            if (dist < 7 && age % 5 == 0) {
                getNavigation().startMovingTo(getX() * 2 - target.getX(), getY(), getZ() * 2 - target.getZ(), 1.2);
            }
            return;
        }
        if (jumpCd > 0) jumpCd--;
        if (slamTicks > 0) slamTicks--;
        if (escapeCd > 0) escapeCd--;
        if (escapeCd == 0 && skill >= 2 && getHealth() < getMaxHealth() * 0.3f && dist < 6 && escape(world, target)) return;

        if (flight != Flight.NONE) {
            fly(world, target);
            return;
        }
        restoreChestplate();

        if (getHealth() < getMaxHealth() * (level == 0 ? 0.3f : 0.55f) && healCd == 0 && startEating()) return;
        if (can(2) && startFlight(world, dist)) return;
        tickBomb(world);
        if (wemmbu) orbitalCannon(world, target);
        if (usePotions(world)) return;
        if (can(1)) useUtility(world, target, dist);
        if (useBlocks(world, target, dist)) return;

        boolean bow = has(s -> s.isOf(Items.BOW) || s.isOf(Items.CROSSBOW)) && (find(BotEntity::isArrow) >= 0
                || isArrow(getOffHandStack()));
        boolean trident = has(s -> s.isOf(Items.TRIDENT));
        if (dist > 8 && (bow || trident) && canSee(target)) {
            shoot(world, target, dist, bow);
        } else {
            melee(world, target, dist);
        }
    }

    private void melee(ServerWorld world, PlayerEntity target, double dist) {
        rangedCharge = 0;
        boolean falling = !isOnGround() && getVelocity().y < 0 && fallDistance > 1.5;
        boolean found = (slamTicks > 0 && hold(s -> s.isOf(Items.MACE)))
                || (falling && hold(s -> s.isOf(Items.MACE)))
                || (can(1) && target.isBlocking() && hold(BotEntity::isAxe))
                || (dist > 3.2 && hold(BotEntity::isSpear))
                || hold(BotEntity::isSword) || hold(BotEntity::isSpear) || hold(BotEntity::isAxe)
                || hold(s -> s.isOf(Items.MACE)) || hold(s -> s.isOf(Items.TRIDENT)) || hold(s -> s.isOf(Items.STICK));

        setSprinting(dist > 4);
        if (age % 8 == 0 || getNavigation().isIdle()) getNavigation().startMovingTo(target, dist > 4 ? 1.25 : 1.0);

        // Wind charge bilan sakrab, tepadan mace urish
        if (can(2) && windCd == 0 && isOnGround() && dist < 6 && has(s -> s.isOf(Items.MACE))) {
            int slot = find(s -> s.isOf(Items.WIND_CHARGE));
            if (slot >= 0) {
                bag.getStack(slot).decrement(1);
                Vec3d to = new Vec3d(target.getX() - getX(), 0, target.getZ() - getZ()).multiply(0.12);
                setVelocity(to.x, 1.15, to.z);
                playSound(SoundEvents.ENTITY_BREEZE_SHOOT, 1, 1);
                windCd = 100;
                return;
            }
        }

        double reach = found && isSpear(getMainHandStack()) ? 4.3 : 3.0;
        boolean smart = level > 0 && skill >= 2;

        // Aylanib harakatlanish (strafe)
        if (smart && dist < 4.5 && isOnGround()) {
            if (--strafeTicks <= 0) {
                strafeTicks = 8 + random.nextInt(14);
                strafeDir = random.nextBoolean() ? 1 : -1;
            }
            double dx = target.getX() - getX();
            double dz = target.getZ() - getZ();
            double len = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
            double push = 0.025 * skill;
            addVelocity(-dz / len * push * strafeDir, 0, dx / len * push * strafeDir);
        }
        // Critical urish uchun sakrash
        if (smart && level == 2 && jumpCd == 0 && attackCd == 6 && isOnGround() && dist < 3.5) {
            jump();
            jumpCd = 20;
        }

        if (dist <= reach && attackCd == 0 && canSee(target)) {
            if (isUsingItem()) clearActiveItem();
            strike(world, target);
            double speed = getAttributeValue(EntityAttributes.ATTACK_SPEED);
            double slower = level == 0 ? 2.0 : level == 1 ? 1.3 : 1.0;
            attackCd = (int) Math.ceil(Math.max(10, 20 / Math.max(0.1, speed)) * slower);
            // Stun slam: bolta qalqonni ochdi, darrov mace
            if (smart && slamTicks == 0 && isAxe(getMainHandStack()) && has(st -> st.isOf(Items.MACE))) {
                attackCd = 4;
                slamTicks = 8;
            }
        } else if (level > 0 && dist < 5 && attackCd > 4 && shieldOff == 0 && getOffHandStack().isOf(Items.SHIELD)) {
            if (!isUsingItem()) setCurrentHand(Hand.OFF_HAND);
        } else if (isUsingItem() && getActiveHand() == Hand.OFF_HAND && dist >= 5) {
            clearActiveItem();
        }
    }

    /** Bitta zarba: critical va qo'shimcha knockback bilan. */
    private void strike(ServerWorld world, PlayerEntity target) {
        swingHand(Hand.MAIN_HAND);
        boolean crit = level > 0 && !isOnGround() && getVelocity().y < 0;
        boolean sprintHit = level > 0 && skill >= 2 && isSprinting() && random.nextInt(4 - skill + 1) == 0;
        if (crit) getAttributeInstance(EntityAttributes.ATTACK_DAMAGE).setBaseValue(1.0 + 2.0 * skill);
        if (sprintHit && !target.isBlocking()) {
            target.takeKnockback(0.35, getX() - target.getX(), getZ() - target.getZ());
        }
        tryAttack(world, target);
        getAttributeInstance(EntityAttributes.ATTACK_DAMAGE).setBaseValue(1.0);
    }

    /** Joni oz qolganda pearl bilan qochadi. */
    private boolean escape(ServerWorld world, PlayerEntity target) {
        int slot = find(st -> st.isOf(Items.ENDER_PEARL));
        if (slot < 0) return false;
        ItemStack stack = bag.getStack(slot);
        EnderPearlEntity pearl = new EnderPearlEntity(world, this, stack.copyWithCount(1));
        ProjectileEntity.spawnWithVelocity(pearl, world, stack,
                getX() - target.getX(), 3, getZ() - target.getZ(), 1.2f, 2);
        stack.decrement(1);
        escapeCd = 200;
        healCd = 0;
        return true;
    }

    /** O'q sochilishi: katta son = yomonroq mo'ljal. */
    private float spread() {
        return (level == 0 ? 14 : level == 1 ? 8 : 4) - skill;
    }

    private boolean can(int needed) {
        return styled || level >= needed;
    }

    private void shoot(ServerWorld world, PlayerEntity target, double dist, boolean bow) {
        if (bow) {
            if (!hold(s -> s.isOf(Items.BOW) || s.isOf(Items.CROSSBOW))) return;
        } else if (!hold(s -> s.isOf(Items.TRIDENT))) {
            return;
        }
        if (dist > 18) getNavigation().startMovingTo(target, 1.0);
        else getNavigation().stop();

        ItemStack weapon = getMainHandStack();
        if (!isUsingItem()) setCurrentHand(Hand.MAIN_HAND);
        int needed = weapon.isOf(Items.CROSSBOW) ? 30 : weapon.isOf(Items.TRIDENT) ? 35 : 22;
        if (level == 0) needed *= 2;
        else if (level == 1) needed = needed * 7 / 5;
        if (++rangedCharge < needed) return;
        rangedCharge = 0;
        clearActiveItem();

        double lead = level == 2 ? dist / 1.8 * (skill / 3.0) : 0;
        double dx = target.getX() + targetSpeed.x * lead - getX();
        double dz = target.getZ() + targetSpeed.z * lead - getZ();
        double dy = target.getY() + 1.0 - (getEyeY() - 0.1) + Math.sqrt(dx * dx + dz * dz) * 0.2;
        if (weapon.isOf(Items.TRIDENT)) {
            TridentEntity thrown = new TridentEntity(world, this, weapon.copy());
            ProjectileEntity.spawnWithVelocity(thrown, world, weapon, dx, dy, dz, 1.6f, spread());
            playSound(SoundEvents.ITEM_TRIDENT_THROW.value(), 1, 1);
            return;
        }
        ItemStack ammo;
        if (isArrow(getOffHandStack())) {
            ammo = getOffHandStack();
        } else {
            int slot = find(BotEntity::isArrow);
            if (slot < 0) return;
            ammo = bag.getStack(slot);
        }
        PersistentProjectileEntity arrow = ProjectileUtil.createArrowProjectile(this, ammo.copyWithCount(1), 1.0f, weapon);
        ProjectileEntity.spawnWithVelocity(arrow, world, ammo, dx, dy, dz, 1.8f, spread());
        ammo.decrement(1);
        playSound(SoundEvents.ENTITY_ARROW_SHOOT, 1, 1);
    }

    // ---------------- Ovqat, olma, potion ----------------

    private boolean startEating() {
        int slot = find(s -> s.isOf(Items.ENCHANTED_GOLDEN_APPLE));
        if (slot < 0) slot = find(s -> s.isOf(Items.GOLDEN_APPLE));
        if (slot < 0) slot = find(s -> s.get(DataComponentTypes.FOOD) != null);
        if (slot < 0) return false;
        consume(slot);
        healCd = 160;
        return true;
    }

    private void consume(int slot) {
        clearActiveItem();
        handBeforeEating = getMainHandStack();
        equipStack(EquipmentSlot.MAINHAND, bag.removeStack(slot));
        setCurrentHand(Hand.MAIN_HAND);
        getNavigation().stop();
    }

    private boolean finishEating() {
        if (handBeforeEating == null) return false;
        if (isUsingItem()) return true;
        ItemStack left = getMainHandStack();
        if (!left.isEmpty()) bag.addStack(left);
        equipStack(EquipmentSlot.MAINHAND, handBeforeEating);
        handBeforeEating = null;
        heal(4);
        return false;
    }

    // ---------------- Pearl, potion, o'rgimchak to'ri ----------------

    private void useUtility(ServerWorld world, PlayerEntity target, double dist) {
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();

        if (pearlCd == 0 && dist > 14) {
            int slot = find(s -> s.isOf(Items.ENDER_PEARL));
            if (slot >= 0) {
                ItemStack stack = bag.getStack(slot);
                EnderPearlEntity pearl = new EnderPearlEntity(world, this, stack.copyWithCount(1));
                ProjectileEntity.spawnWithVelocity(pearl, world, stack, dx, target.getY() - getY() + dist * 0.2, dz, 1.5f, 1);
                stack.decrement(1);
                pearlCd = 200;
            }
        }

        if (potionCd == 0 && dist < 9) {
            int slot = find(s -> isPotion(s) && !s.isOf(Items.POTION) && !isGood(s));
            if (slot >= 0) {
                throwPotion(world, slot, dx, dist * 0.15, dz, 0.8f);
                potionCd = 200;
            }
        }

        if (can(2) && webCd == 0 && dist < 5) {
            int slot = find(s -> s.isOf(Items.COBWEB));
            BlockPos pos = target.getBlockPos();
            if (slot >= 0 && world.getBlockState(pos).isAir()) {
                TempBlocks.place(world, pos, Blocks.COBWEB.getDefaultState(), 200);
                bag.getStack(slot).decrement(1);
                webCd = 240;
            }
        }
    }

    // ---------------- Potionlar ----------------

    private static boolean isPotion(ItemStack s) {
        return s.isOf(Items.POTION) || s.isOf(Items.SPLASH_POTION) || s.isOf(Items.LINGERING_POTION);
    }

    private static boolean isGood(ItemStack stack) {
        PotionContentsComponent contents = stack.get(DataComponentTypes.POTION_CONTENTS);
        if (contents == null) return false;
        for (StatusEffectInstance effect : contents.getEffects()) {
            if (effect.getEffectType().value().isBeneficial()) return true;
        }
        return false;
    }

    private static boolean isHealing(ItemStack stack) {
        PotionContentsComponent contents = stack.get(DataComponentTypes.POTION_CONTENTS);
        if (contents == null) return false;
        for (StatusEffectInstance effect : contents.getEffects()) {
            if (effect.getEffectType().value().isInstant() && effect.getEffectType().value().isBeneficial()) return true;
        }
        return false;
    }

    private boolean isMissingBuff(ItemStack stack) {
        PotionContentsComponent contents = stack.get(DataComponentTypes.POTION_CONTENTS);
        if (contents == null) return false;
        for (StatusEffectInstance effect : contents.getEffects()) {
            if (effect.getEffectType().value().isBeneficial() && !effect.getEffectType().value().isInstant()
                    && !hasStatusEffect(effect.getEffectType())) return true;
        }
        return false;
    }

    private void throwPotion(ServerWorld world, int slot, double x, double y, double z, float power) {
        ItemStack stack = bag.getStack(slot);
        ProjectileEntity potion = stack.isOf(Items.LINGERING_POTION)
                ? new LingeringPotionEntity(world, this, stack.copyWithCount(1))
                : new SplashPotionEntity(world, this, stack.copyWithCount(1));
        ProjectileEntity.spawnWithVelocity(potion, world, stack, x, y, z, power, 1);
        stack.decrement(1);
    }

    /** Joni kamaysa davolovchi, kuch kerak bo'lsa kuchaytiruvchi potion. */
    private boolean usePotions(ServerWorld world) {
        if (healPotionCd > 0) {
            healPotionCd--;
            return false;
        }
        int slot = getHealth() < getMaxHealth() * 0.6f ? find(s -> isPotion(s) && isHealing(s)) : -1;
        if (slot < 0) slot = find(s -> isPotion(s) && isMissingBuff(s));
        if (slot < 0) return false;
        healPotionCd = level == 0 ? 80 : level == 1 ? 40 : 20;
        if (bag.getStack(slot).isOf(Items.POTION)) {
            consume(slot);
            return true;
        }
        throwPotion(world, slot, 0, -1, 0, 0.5f);
        return false;
    }

    // ---------------- Blok, lava, suv, cart, crystal ----------------

    private boolean useBlocks(ServerWorld world, PlayerEntity target, double dist) {
        if (blockCd > 0) blockCd--;
        if (lavaCd > 0) lavaCd--;
        if (cartCd > 0) cartCd--;
        if (crystalCd > 0) crystalCd--;
        int slow = level == 0 ? 3 : level == 1 ? 2 : 1;

        if (isOnFire()) {
            int water = find(s -> s.isOf(Items.WATER_BUCKET));
            if (water >= 0) TempBlocks.place(world, getBlockPos(), Blocks.WATER.getDefaultState(), 30);
        }

        BlockPos feet = target.getBlockPos();
        if (lavaCd == 0 && dist < 5 && find(s -> s.isOf(Items.LAVA_BUCKET)) >= 0
                && TempBlocks.place(world, feet, Blocks.LAVA.getDefaultState(), 40)) {
            lavaCd = 160 * slow;
        }

        if (bomb == null && cartCd == 0 && dist > 2 && dist < 10) {
            int cart = find(s -> s.isOf(Items.TNT_MINECART));
            int rail = find(s -> s.isOf(Items.RAIL));
            if (cart >= 0 && rail >= 0 && TempBlocks.place(world, feet, Blocks.RAIL.getDefaultState(), 60)) {
                Entity minecart = EntityType.TNT_MINECART.create(world, SpawnReason.TRIGGERED);
                if (minecart != null) {
                    minecart.refreshPositionAndAngles(feet.getX() + 0.5, feet.getY() + 0.1, feet.getZ() + 0.5, 0, 0);
                    world.spawnEntity(minecart);
                    bag.getStack(cart).decrement(1);
                    bag.getStack(rail).decrement(1);
                    bomb = minecart;
                    fuse = 10 * slow;
                    cartCd = 100 * slow;
                }
            }
        }

        if (bomb == null && crystalCd == 0 && dist > 2 && dist < 6) {
            int crystal = find(s -> s.isOf(Items.END_CRYSTAL));
            int obsidian = find(s -> s.isOf(Items.OBSIDIAN));
            if (crystal >= 0 && obsidian >= 0) {
                BlockPos base = feet.offset(getHorizontalFacing().getOpposite());
                if (TempBlocks.place(world, base, Blocks.OBSIDIAN.getDefaultState(), 100)) {
                    EndCrystalEntity end = new EndCrystalEntity(world, base.getX() + 0.5, base.getY() + 1, base.getZ() + 0.5);
                    end.setShowBottom(false);
                    world.spawnEntity(end);
                    bag.getStack(crystal).decrement(1);
                    bag.getStack(obsidian).decrement(1);
                    bomb = end;
                    fuse = 8 * slow;
                    crystalCd = 50 * slow;
                }
            }
        }

        // Siz balandda bo'lsangiz yoki oldinda bo'shliq bo'lsa, blok qo'yadi
        if (blockCd == 0) {
            int slot = find(s -> s.isOf(Items.OAK_PLANKS) || s.isOf(Items.WHITE_WOOL));
            if (slot >= 0) {
                BlockState block = bag.getStack(slot).isOf(Items.WHITE_WOOL)
                        ? Blocks.WHITE_WOOL.getDefaultState() : Blocks.OAK_PLANKS.getDefaultState();
                BlockPos ahead = getBlockPos().offset(getHorizontalFacing()).down();
                if (target.getY() - getY() > 1.5 && dist < 8 && isOnGround()) {
                    BlockPos under = getBlockPos();
                    jump();
                    setPosition(getX(), getY() + 1.0, getZ());
                    if (TempBlocks.place(world, under, block, 600)) bag.getStack(slot).decrement(1);
                    blockCd = 10 * slow;
                    return true;
                }
                if (world.getBlockState(ahead).isAir() && world.getBlockState(ahead.down()).isAir()
                        && target.getY() >= getY() - 1) {
                    if (TempBlocks.place(world, ahead, block, 600)) bag.getStack(slot).decrement(1);
                    blockCd = 3 * slow;
                }
            }
        }
        return false;
    }

    /** Cart yoki crystal portlashi: arena bloklarini buzmaydi. */
    private void tickBomb(ServerWorld world) {
        if (bomb == null) return;
        if (bomb.isRemoved()) {
            bomb = null;
            return;
        }
        if (--fuse > 0) return;
        Vec3d pos = new Vec3d(bomb.getX(), bomb.getY(), bomb.getZ());
        bomb.discard();
        bomb = null;
        world.createExplosion(this, pos.x, pos.y, pos.z, 3.5f, World.ExplosionSourceType.NONE);
    }

    // ---------------- Orbital cannon ----------------

    /** Ogohlantirib, belgilangan joyga osmondan TNT yog'diradi. Arena buzilmaydi. */
    private void orbitalCannon(ServerWorld world, PlayerEntity target) {
        if (cannonMark == null) {
            if (cannonCd > 0) {
                cannonCd--;
                return;
            }
            cannonMark = new Vec3d(target.getX(), target.getY(), target.getZ());
            cannonTicks = 30;
            if (target instanceof ServerPlayerEntity player) {
                player.sendMessage(Text.literal("Wemmbu: ORBITAL CANNON! Run!"), true);
            }
            for (int i = 0; i < 9; i++) {
                double angle = i * Math.PI / 4;
                double r = i == 8 ? 0 : 2.5;
                TntEntity tnt = new TntEntity(world, cannonMark.x + Math.cos(angle) * r, cannonMark.y + 14,
                        cannonMark.z + Math.sin(angle) * r, this);
                tnt.setFuse(200);
                world.spawnEntity(tnt);
                shells.add(tnt);
            }
            return;
        }
        if (--cannonTicks > 0) return;
        for (TntEntity tnt : shells) {
            double x = tnt.getX();
            double z = tnt.getZ();
            tnt.discard();
            world.createExplosion(this, x, cannonMark.y + 0.5, z, 2.5f, World.ExplosionSourceType.NONE);
        }
        shells.clear();
        cannonMark = null;
        cannonCd = level == 0 ? 600 : level == 1 ? 440 : 300;
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        for (TntEntity tnt : shells) tnt.discard();
        shells.clear();
        super.remove(reason);
    }

    // ---------------- Elitra ----------------

    private boolean startFlight(ServerWorld world, double dist) {
        boolean wearing = getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
        boolean mace = has(s -> s.isOf(Items.MACE));
        if (flightCd > 0 || !isOnGround() || (!wearing && find(s -> s.isOf(Items.ELYTRA)) < 0)) return false;
        if (dist < 16 && !mace) return false;
        int rocket = find(s -> s.isOf(Items.FIREWORK_ROCKET));
        if (rocket < 0) return false;

        if (!wearing) {
            int elytra = find(s -> s.isOf(Items.ELYTRA));
            chestBeforeElytra = getEquippedStack(EquipmentSlot.CHEST);
            equipStack(EquipmentSlot.CHEST, bag.removeStack(elytra));
        }
        clearActiveItem();
        getNavigation().stop();
        bag.getStack(rocket).decrement(1);
        playSound(SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, 1, 1);
        setVelocity(0, 1.0, 0);
        flight = Flight.CLIMB;
        flightTime = 0;
        return true;
    }

    private void fly(ServerWorld world, PlayerEntity target) {
        flightTime++;
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        boolean mace = has(s -> s.isOf(Items.MACE));

        if (flight == Flight.CLIMB) {
            if (flightTime > 5) setFlag(GLIDING_FLAG_INDEX, true);
            double height = getY() - target.getY();
            double goalY = mace ? target.getY() + 14 : target.getY() + 1;
            Vec3d way = new Vec3d(dx, (mace ? goalY : target.getY() + Math.min(8, flat * 0.4)) - getY(), dz).normalize();
            double up = mace && height < 12 ? 0.6 : way.y * 0.8;
            setVelocity(way.x * 0.8, up, way.z * 0.8);
            setYaw((float) Math.toDegrees(Math.atan2(-dx, dz)));

            if (mace && height > 9 && flat < 4) {
                flight = Flight.DIVE;
                setFlag(GLIDING_FLAG_INDEX, false);
                // Navbatma-navbat: mace, keyin spear
                spearDive = dives++ % 2 == 1 && hold(BotEntity::isSpear);
                if (!spearDive) hold(s -> s.isOf(Items.MACE));
            } else if (!mace && distanceTo(target) < 3.5) {
                hold(s -> isSword(s) || isSpear(s) || isAxe(s));
                swingHand(Hand.MAIN_HAND);
                tryAttack(world, target);
                endFlight();
            }
        } else {
            setVelocity(dx * 0.25, Math.max(getVelocity().y - 0.08, -1.6), dz * 0.25);
            if (distanceTo(target) < (spearDive ? 4.6 : 3.8)) {
                swingHand(Hand.MAIN_HAND);
                if (spearDive) getAttributeInstance(EntityAttributes.ATTACK_DAMAGE).setBaseValue(9.0);
                tryAttack(world, target);
                getAttributeInstance(EntityAttributes.ATTACK_DAMAGE).setBaseValue(1.0);
                setVelocity(0, 0.4, 0);
                onLanding();
                endFlight();
                return;
            }
        }
        if (flightTime > 120 || (flightTime > 10 && isOnGround())) endFlight();
    }

    private void endFlight() {
        flight = Flight.NONE;
        flightCd = wemmbu ? 40 : 100;
        setFlag(GLIDING_FLAG_INDEX, false);
    }

    private void restoreChestplate() {
        if (chestBeforeElytra == null || !isOnGround()) return;
        bag.addStack(getEquippedStack(EquipmentSlot.CHEST));
        equipStack(EquipmentSlot.CHEST, chestBeforeElytra);
        chestBeforeElytra = null;
    }
}
