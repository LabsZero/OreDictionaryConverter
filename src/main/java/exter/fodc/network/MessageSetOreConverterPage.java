package exter.fodc.network;

import exter.fodc.ModOreDicConvert;
import exter.fodc.container.ContainerOreConverter;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;

public class MessageSetOreConverterPage implements IMessage {
    private int playerId;
    private int page;

    public MessageSetOreConverterPage() {
    }

    public MessageSetOreConverterPage(int playerId, int page) {
        this.playerId = playerId;
        this.page = page;
    }

    public void fromBytes(ByteBuf buf) {
        this.playerId = buf.readInt();
        this.page = buf.readInt();
    }

    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.playerId);
        buf.writeInt(this.page);
    }

    public int getPage() {
        return page;
    }

    public static class Handler implements IMessageHandler<MessageSetOreConverterPage, IMessage> {
        public IMessage onMessage(MessageSetOreConverterPage message, MessageContext ctx) {
            if (ctx.side == Side.SERVER) {
                EntityPlayer player = (EntityPlayer) ctx.getServerHandler().player.getEntityWorld().getEntityByID(message.playerId);
                ContainerOreConverter container = (ContainerOreConverter) player.openContainer;
                container.setPage(message.page, false);
            } else {
                ModOreDicConvert.proxy.handleClientMessage(message, ctx);
            }

            return null;
        }
    }
}
