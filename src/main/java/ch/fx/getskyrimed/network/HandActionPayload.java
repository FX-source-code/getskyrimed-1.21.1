package ch.fx.getskyrimed.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import static ch.fx.getskyrimed.GetSkyrimed.MOD_ID;

public record HandActionPayload(boolean leftHand, boolean rightHand, int hitId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<HandActionPayload> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(MOD_ID, "hand_action_payload"));

    public static final StreamCodec<ByteBuf, HandActionPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public HandActionPayload decode(ByteBuf buffer) {
            return new HandActionPayload(buffer.readBoolean(), buffer.readBoolean(), buffer.readInt());
        }

        @Override
        public void encode(ByteBuf buffer, HandActionPayload value) {
            buffer.writeBoolean(value.leftHand());
            buffer.writeBoolean(value.rightHand());
            buffer.writeInt(value.hitId());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
