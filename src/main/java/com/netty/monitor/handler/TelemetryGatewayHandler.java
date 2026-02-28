package com.netty.monitor.handler;

import com.netty.monitor.dto.BoilerTelemetryDto;
import com.netty.monitor.service.MonitoringService;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.util.concurrent.GlobalEventExecutor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@ChannelHandler.Sharable
@RequiredArgsConstructor
public class TelemetryGatewayHandler extends SimpleChannelInboundHandler<BoilerTelemetryDto> {

    private final MonitoringService monitoringService;

    // Thread-safe group to track all active device connections
    private static final ChannelGroup ACTIVE_CHANNELS = new DefaultChannelGroup(GlobalEventExecutor.INSTANCE);
    private static final List<String> TARGET_KEYWORDS = List.of("power", "water");

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        ACTIVE_CHANNELS.add(ctx.channel());
        log.info("New device connected: {}. Total active connections: {}",
                ctx.channel().remoteAddress(), ACTIVE_CHANNELS.size());

        super.channelActive(ctx);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        log.info("Device disconnected: {}. Total active connections: {}",
                ctx.channel().remoteAddress(), ACTIVE_CHANNELS.size() - 1);

        super.channelInactive(ctx);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, BoilerTelemetryDto msg) throws Exception {
        String payload = msg.getPayload().toLowerCase();

        boolean containsKeyword = TARGET_KEYWORDS.stream().anyMatch(payload::contains);

        if (containsKeyword) {
            log.warn("Keyword matched! Forwarding packet from {} to monitoring service.", msg.getDeviceId());
            monitoringService.broadcastFilteredPacket(msg);
        }

        // Pass the DTO down to the custom RPC framework for actual business logic
        ctx.fireChannelRead(msg);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.error("Connection error: {}", cause.getMessage());
        ctx.close();
    }
}
