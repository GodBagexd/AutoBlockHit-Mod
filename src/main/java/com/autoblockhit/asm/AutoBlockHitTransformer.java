package com.autoblockhit.asm;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

import static org.objectweb.asm.Opcodes.*;

public class AutoBlockHitTransformer implements IClassTransformer {

    private static final String OBF_ITEM_RENDERER = "bip";
    private static final String DEOBF_ITEM_RENDERER = "net.minecraft.client.renderer.ItemRenderer";

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null) return null;

        if (name.equals(OBF_ITEM_RENDERER) || transformedName.equals(DEOBF_ITEM_RENDERER)) {
            System.out.println("[AutoBlockHit] Hooking ItemRenderer");
            return hookItemRenderer(bytes);
        }

        return bytes;
    }

    private byte[] hookItemRenderer(byte[] bytes) {
        ClassNode cn = readClass(bytes);
        int hooks = 0;

        for (MethodNode mn : cn.methods) {
            if ((mn.name.equals("a") || mn.name.equals("renderItemInFirstPerson")) &&
                mn.desc.equals("(F)V")) {

                InsnList inject = new InsnList();
                inject.add(new VarInsnNode(FLOAD, 1));
                inject.add(new MethodInsnNode(INVOKESTATIC,
                    "com/autoblockhit/AutoBlockHitHandler",
                    "onPreRenderItem", "(F)V", false));

                mn.instructions.insert(inject);
                hooks++;
            }
        }

        System.out.println("[AutoBlockHit] ItemRenderer: " + hooks + " hooks");
        return writeClass(cn);
    }

    private ClassNode readClass(byte[] bytes) {
        ClassNode cn = new ClassNode();
        ClassReader cr = new ClassReader(bytes);
        cr.accept(cn, 0);
        return cn;
    }

    private byte[] writeClass(ClassNode cn) {
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cn.accept(cw);
        return cw.toByteArray();
    }
}
