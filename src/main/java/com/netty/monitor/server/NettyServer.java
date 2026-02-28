package com.netty.monitor.server;

import com.netty.monitor.netty.NettyChannelInitializer;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NettyServer {

    private final NettyChannelInitializer nettyChannelInitializer;

    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;

    // Running Netty on 9090 leaves 8080 open for your future Web Monitoring Dashboard
    private static final int TCP_PORT = 9090;

    @EventListener(ApplicationReadyEvent.class)
    public void startServer() throws InterruptedException {
        // Boss handles incoming connections, Worker handles the I/O traffic
        bossGroup = new NioEventLoopGroup(1);
        workerGroup = new NioEventLoopGroup();

        ServerBootstrap b = new ServerBootstrap();
        b.group(bossGroup, workerGroup)
                .channel(NioServerSocketChannel.class)
                .childHandler(nettyChannelInitializer);

        // Bind and start to accept incoming connections
        ChannelFuture channelFuture = b.bind(TCP_PORT).sync();
        log.info("🔥 Netty IoT TCP Gateway successfully started on port: {}", TCP_PORT);
    }

    @PreDestroy
    public void stopServer() {
        log.info("Shutting down Netty server...");
        if (bossGroup != null) bossGroup.shutdownGracefully();
        if (workerGroup != null) workerGroup.shutdownGracefully();
    }
}