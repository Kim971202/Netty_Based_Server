package com.netty.monitor.client;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BoilerClientHandler extends ChannelInboundHandlerAdapter {

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        // Simulating the payload. Since your server is looking for "power" and "water",
        // we include them here to trigger your KeywordFilteringHandler!
        String simulatedPayload = "{\"deviceId\": \"boiler-tx-99\", \"payload\": \"Status OK. Water pressure stable, power consumption normal.\"}";

        ctx.writeAndFlush(simulatedPayload);
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        // If your server sends an ACK back, the client will log it here
        log.info("Received from server: {}", msg);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.error("Client encountered an error: {}", cause.getMessage());
        ctx.close();
    }
}