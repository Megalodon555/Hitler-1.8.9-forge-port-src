// Forge port by Keplerqq, based on the original client by ProMcHacks.
package com.keplerqq.hitler.core;

import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraftforge.fml.relauncher.FMLLaunchHandler;
import net.minecraftforge.fml.relauncher.Side;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public final class HitlerTransformer implements IClassTransformer, Opcodes {
    private static final String HOOKS = "com/keplerqq/hitler/core/Hooks";
    private static final String PLAYER = "Lnet/minecraft/entity/player/EntityPlayer;";
    private static final String LOCAL_PLAYER = "Lnet/minecraft/client/entity/EntityPlayerSP;";
    private static final String PACKET = "Lnet/minecraft/network/Packet;";
    private static final String BLOCK_ACCESS = "Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/BlockPos;";

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytecode) {
        if (bytecode == null || transformedName == null || FMLLaunchHandler.side() == Side.SERVER) {
            return bytecode;
        }

        switch (transformedName) {
            case "net.minecraft.block.Block":
            case "net.minecraft.entity.Entity":
            case "net.minecraft.entity.player.EntityPlayer":
            case "net.minecraft.client.entity.EntityPlayerSP":
            case "net.minecraft.client.multiplayer.PlayerControllerMP":
            case "net.minecraft.client.network.NetHandlerPlayClient":
            case "net.minecraft.client.renderer.EntityRenderer":
            case "net.minecraft.client.renderer.ItemRenderer":
                break;
            default:
                return bytecode;
        }

        ClassNode type = new ClassNode();
        new ClassReader(bytecode).accept(type, 0);
        switch (transformedName) {
            case "net.minecraft.block.Block":
                patchBlock(type);
                break;
            case "net.minecraft.entity.Entity":
                freecamReturnsFalse(method(type, "isInWater", "func_70090_H", "()Z"));
                break;
            case "net.minecraft.entity.player.EntityPlayer":
                freecamReturnsFalse(method(type, "isEntityInsideOpaqueBlock", "func_70094_T", "()Z"));
                patchKeepSprint(type);
                break;
            case "net.minecraft.client.entity.EntityPlayerSP":
                freecamReturnsFalse(method(type, "pushOutOfBlocks", "func_145771_j", "(DDD)Z"));
                patchPlayerTick(type);
                break;
            case "net.minecraft.client.multiplayer.PlayerControllerMP":
                method(type, "attackEntity", "func_78764_a", "(" + PLAYER + "Lnet/minecraft/entity/Entity;)V")
                        .instructions.insert(playerHook("beforeAttack", PLAYER, 1));
                break;
            case "net.minecraft.client.network.NetHandlerPlayClient":
                patchSendQueue(type);
                break;
            case "net.minecraft.client.renderer.EntityRenderer":
                patchReach(type);
                break;
            case "net.minecraft.client.renderer.ItemRenderer":
                patchBlockhit(type);
                break;
            default:
                throw new AssertionError(transformedName);
        }

        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        type.accept(writer);
        return writer.toByteArray();
    }

    private static void patchBlock(ClassNode type) {
        InsnList showSide = new InsnList();
        showSide.add(new VarInsnNode(ALOAD, 0));
        showSide.add(hook("showBlock", "(Lnet/minecraft/block/Block;)Z"));
        guardedIntReturn(method(type, "shouldSideBeRendered", "func_176225_a",
                "(" + BLOCK_ACCESS + "Lnet/minecraft/util/EnumFacing;)Z"), "xrayEnabled", showSide);

        InsnList brightness = new InsnList();
        brightness.add(new LdcInsnNode(1_000_000_000));
        guardedIntReturn(method(type, "getMixedBrightnessForBlock", "func_176207_c", "(" + BLOCK_ACCESS + ")I"),
                "xrayEnabled", brightness);
    }

    private static void freecamReturnsFalse(MethodNode method) {
        InsnList result = new InsnList();
        result.add(new InsnNode(ICONST_0));
        guardedIntReturn(method, "freecamEnabled", result);
    }

    private static void guardedIntReturn(MethodNode method, String predicate, InsnList result) {
        LabelNode vanilla = new LabelNode();
        InsnList entry = new InsnList();
        entry.add(hook(predicate, "()Z"));
        entry.add(new JumpInsnNode(IFEQ, vanilla));
        entry.add(result);
        entry.add(new InsnNode(IRETURN));
        entry.add(vanilla);
        entry.add(new FrameNode(F_SAME, 0, null, 0, null));
        method.instructions.insert(entry);
    }

    private static void patchKeepSprint(ClassNode type) {
        MethodNode attack = method(type, "attackTargetEntityWithCurrentItem", "func_71059_n",
                "(Lnet/minecraft/entity/Entity;)V");
        for (AbstractInsnNode instruction : attack.instructions.toArray()) {
            if (isCall(instruction, "setSprinting", "func_70031_b", "(Z)V")) {
                attack.instructions.set(instruction, hook("attackSprintReset", "(" + PLAYER + "Z)V"));
                return;
            }
        }
        throw missing(attack, "sprint reset");
    }

    private static void patchPlayerTick(ClassNode type) {
        MethodNode tick = method(type, "onLivingUpdate", "func_70636_d", "()V");
        tick.instructions.insert(playerHook("playerTick", LOCAL_PLAYER, 0));

        int multipliers = 0;
        for (AbstractInsnNode instruction : tick.instructions.toArray()) {
            if (isConstant(instruction, 0.2F)) {
                tick.instructions.insert(instruction, hook("itemSlowdown", "(F)F"));
                multipliers++;
            } else if (multipliers == 2 && instruction instanceof FieldInsnNode && instruction.getOpcode() == PUTFIELD) {
                FieldInsnNode field = (FieldInsnNode) instruction;
                if (matches(field.name, "sprintToggleTimer", "field_71156_d")) {
                    tick.instructions.insert(instruction, playerHook("afterItemSlowdown", LOCAL_PLAYER, 0));
                    return;
                }
            }
        }
        throw missing(tick, "item slowdown");
    }

    private static void patchSendQueue(ClassNode type) {
        InsnList rewrite = new InsnList();
        rewrite.add(new VarInsnNode(ALOAD, 1));
        rewrite.add(hook("rewriteQueuedPosition", "(" + PACKET + ")" + PACKET));
        rewrite.add(new VarInsnNode(ASTORE, 1));
        method(type, "addToSendQueue", "func_147297_a", "(" + PACKET + ")V").instructions.insert(rewrite);
    }

    private static void patchReach(ClassNode type) {
        MethodNode pick = method(type, "getMouseOver", "func_78473_a", "(F)V");
        int rayDistance = -1;
        int hitDistance = -1;
        boolean atCreativeBranch = false;
        boolean insertedDistances = false;
        AbstractInsnNode lastLimit = null;
        for (AbstractInsnNode instruction : pick.instructions.toArray()) {
            if (isCall(instruction, "extendedReach", "func_78749_i", "()Z")) {
                atCreativeBranch = true;
            } else if (atCreativeBranch && isConstant(instruction, 6.0D)) {
                AbstractInsnNode store = nextOpcode(instruction);
                if (store instanceof VarInsnNode && store.getOpcode() == DSTORE) {
                    if (rayDistance == -1) {
                        rayDistance = ((VarInsnNode) store).var;
                    } else {
                        hitDistance = ((VarInsnNode) store).var;
                    }
                }
            } else if (hitDistance != -1 && !insertedDistances && instruction instanceof FieldInsnNode
                    && instruction.getOpcode() == GETFIELD
                    && matches(((FieldInsnNode) instruction).name, "objectMouseOver", "field_71476_x")) {
                InsnList distances = new InsnList();
                adjustDistance(distances, rayDistance);
                adjustDistance(distances, hitDistance);
                pick.instructions.insertBefore(instruction, distances);
                insertedDistances = true;
            } else if (isConstant(instruction, 3.0D)) {
                lastLimit = instruction;
            }
        }
        if (!insertedDistances || lastLimit == null) {
            throw missing(pick, "entity picking distances");
        }
        pick.instructions.insert(lastLimit, hook("entityRayLength", "(D)D"));
    }

    private static void adjustDistance(InsnList instructions, int slot) {
        instructions.add(new VarInsnNode(DLOAD, slot));
        instructions.add(hook("entityRayLength", "(D)D"));
        instructions.add(new VarInsnNode(DSTORE, slot));
    }

    private static void patchBlockhit(ClassNode type) {
        MethodNode render = method(type, "renderItemInFirstPerson", "func_78440_a", "(F)V");
        int swing = -1;
        for (AbstractInsnNode instruction : render.instructions.toArray()) {
            if (isCall(instruction, "getSwingProgress", "func_70678_g", "(F)F")) {
                AbstractInsnNode store = nextOpcode(instruction);
                if (store instanceof VarInsnNode && store.getOpcode() == FSTORE) {
                    swing = ((VarInsnNode) store).var;
                }
            } else if (swing != -1 && isCall(instruction, "transformFirstPersonItem", "func_178096_b", "(FF)V")) {
                AbstractInsnNode loadThis = nextOpcode(instruction);
                AbstractInsnNode nextCall = loadThis == null ? null : nextOpcode(loadThis);
                if (isCall(nextCall, "func_178103_d", "func_178103_d", "()V")) {
                    InsnList replaceSwing = new InsnList();
                    replaceSwing.add(new InsnNode(POP));
                    replaceSwing.add(new VarInsnNode(FLOAD, swing));
                    replaceSwing.add(hook("blockingSwing", "(F)F"));
                    render.instructions.insertBefore(instruction, replaceSwing);
                    return;
                }
            }
        }
        throw missing(render, "blocking item transform");
    }

    private static MethodNode method(ClassNode type, String mcp, String srg, String descriptor) {
        for (MethodNode method : type.methods) {
            if (matches(method.name, mcp, srg) && method.desc.equals(descriptor)) {
                return method;
            }
        }
        throw new IllegalStateException("Hitler could not find " + type.name + "." + mcp + descriptor);
    }

    private static boolean isCall(AbstractInsnNode instruction, String mcp, String srg, String descriptor) {
        if (!(instruction instanceof MethodInsnNode)) {
            return false;
        }
        MethodInsnNode call = (MethodInsnNode) instruction;
        return matches(call.name, mcp, srg) && call.desc.equals(descriptor);
    }

    private static boolean matches(String name, String mcp, String srg) {
        return name.equals(mcp) || name.equals(srg);
    }

    private static boolean isConstant(AbstractInsnNode instruction, Object value) {
        return instruction instanceof LdcInsnNode && value.equals(((LdcInsnNode) instruction).cst);
    }

    private static AbstractInsnNode nextOpcode(AbstractInsnNode instruction) {
        AbstractInsnNode next = instruction.getNext();
        while (next != null && next.getOpcode() < 0) {
            next = next.getNext();
        }
        return next;
    }

    private static InsnList playerHook(String name, String player, int slot) {
        InsnList instructions = new InsnList();
        instructions.add(new VarInsnNode(ALOAD, slot));
        instructions.add(hook(name, "(" + player + ")V"));
        return instructions;
    }

    private static MethodInsnNode hook(String name, String descriptor) {
        return new MethodInsnNode(INVOKESTATIC, HOOKS, name, descriptor, false);
    }

    private static IllegalStateException missing(MethodNode method, String point) {
        return new IllegalStateException("Hitler could not locate the " + point + " in " + method.name);
    }
}
