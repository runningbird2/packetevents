package io.github.retrooper.packetevents.util.viaversion;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.util.reflection.Reflection;
import com.viaversion.viaversion.api.connection.UserConnection;
import io.netty.channel.Channel;

import java.lang.reflect.Field;

public class ViaVersionAccessorImpl implements ViaVersionAccessor {

    private static Field CONNECTION_FIELD;

    @Override
    public int getProtocolVersion(User user) {
        try {
            Object viaEncoder = ((Channel) user.getChannel()).pipeline().get("via-encoder");
            if (viaEncoder == null) {
                return -1;
            }
            if (CONNECTION_FIELD == null) {
                Field connectionField = Reflection.getField(viaEncoder.getClass(), "connection");
                if (connectionField == null) {
                    connectionField = Reflection.getField(viaEncoder.getClass(), "info");
                }
                CONNECTION_FIELD = connectionField;
            }
            if (CONNECTION_FIELD != null) {
                Object connectionObj = CONNECTION_FIELD.get(viaEncoder);
                if (connectionObj instanceof UserConnection) {
                    return ((UserConnection) connectionObj).getProtocolInfo().getProtocolVersion();
                }
            }
            var connectionMethod = Reflection.getMethodExact(viaEncoder.getClass(), "connection", UserConnection.class);
            if (connectionMethod != null) {
                Object connectionObj = connectionMethod.invoke(viaEncoder);
                if (connectionObj instanceof UserConnection) {
                    return ((UserConnection) connectionObj).getProtocolInfo().getProtocolVersion();
                }
            }
            return -1;
        } catch (ReflectiveOperationException e) {
            PacketEvents.getAPI().getLogManager().warn("Unable to grab ViaVersion client version for player!");
            return -1;
        }
    }
}
