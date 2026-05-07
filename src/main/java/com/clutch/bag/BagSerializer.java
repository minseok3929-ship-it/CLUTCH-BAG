package com.clutch.bag;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

public final class BagSerializer {
    private BagSerializer() {
    }

    public static String serialize(Inventory inventory) {
        return serialize(inventory.getContents());
    }

    public static String serialize(ItemStack[] contents) {
        try (ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
             BukkitObjectOutputStream outputStream = new BukkitObjectOutputStream(byteStream)) {
            outputStream.writeInt(contents.length);
            for (ItemStack itemStack : contents) {
                outputStream.writeObject(itemStack);
            }
            return Base64.getEncoder().encodeToString(byteStream.toByteArray());
        } catch (IOException exception) {
            throw new IllegalStateException("가방 아이템을 직렬화할 수 없습니다.", exception);
        }
    }

    public static ItemStack[] deserialize(String base64) {
        if (base64 == null || base64.isBlank()) {
            return new ItemStack[ClutchBagPlugin.BAG_SIZE];
        }

        byte[] data = Base64.getDecoder().decode(base64);
        try (ByteArrayInputStream byteStream = new ByteArrayInputStream(data);
             BukkitObjectInputStream inputStream = new BukkitObjectInputStream(byteStream)) {
            int size = inputStream.readInt();
            ItemStack[] contents = new ItemStack[size];
            for (int slot = 0; slot < size; slot++) {
                contents[slot] = (ItemStack) inputStream.readObject();
            }
            return contents;
        } catch (IOException | ClassNotFoundException exception) {
            throw new IllegalStateException("가방 아이템을 역직렬화할 수 없습니다.", exception);
        }
    }
}
