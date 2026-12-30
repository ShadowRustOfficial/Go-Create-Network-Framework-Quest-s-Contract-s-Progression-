package com.shadowrustofficial.gocreate.network;
import net.minecraft.network.FriendlyByteBuf;import net.minecraft.network.codec.ByteBufCodecs;import net.minecraft.network.codec.StreamCodec;import net.minecraft.network.protocol.common.custom.CustomPacketPayload;import net.minecraft.resources.ResourceLocation;import java.util.List;import io.netty.buffer.ByteBuf;
public record ProgressSyncPayload(int eraTier,List<String> completed,List<String> discoveries,String contractId,boolean contractComplete) implements CustomPacketPayload {
 public static final Type<ProgressSyncPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("gocreate_civilisation","progress_sync"));
 public static final StreamCodec<ByteBuf,ProgressSyncPayload> STREAM_CODEC=StreamCodec.composite(
  ByteBufCodecs.VAR_INT,ProgressSyncPayload::eraTier,
  ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),ProgressSyncPayload::completed,
  ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),ProgressSyncPayload::discoveries,
  ByteBufCodecs.STRING_UTF8,ProgressSyncPayload::contractId,
  ByteBufCodecs.BOOL,ProgressSyncPayload::contractComplete,
  ProgressSyncPayload::new);
 public ProgressSyncPayload{completed=List.copyOf(completed);discoveries=List.copyOf(discoveries);contractId=contractId==null?"":contractId;}
 @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
