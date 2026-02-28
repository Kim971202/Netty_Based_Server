package com.netty.monitor.client;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.string.StringEncoder;

public class BoilerClientInitializer extends ChannelInitializer<SocketChannel> {

    @Override
    protected void initChannel(SocketChannel ch) {
        ch.pipeline()
                // Encodes our string payload into ByteBufs before sending it over the network
                .addLast(new StringEncoder())
                // Our custom handler that actually fires off the data
                .addLast(new BoilerClientHandler());
    }
}