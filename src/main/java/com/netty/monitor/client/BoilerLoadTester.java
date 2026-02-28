package com.netty.monitor.client;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

@Slf4j
public class BoilerLoadTester {

    private final String host;
    private final int port;
    private final int totalConnections;
    private final int delayBetweenConnectionsMs;

    public BoilerLoadTester(String host, int port, int totalConnections, int delayBetweenConnectionsMs) {
        this.host = host;
        this.port = port;
        this.totalConnections = totalConnections;
        this.delayBetweenConnectionsMs = delayBetweenConnectionsMs;
    }

    public void startLoadTest() {
        // Share one EventLoopGroup across ALL simulated clients for resource efficiency
        EventLoopGroup sharedGroup = new NioEventLoopGroup();
        List<ChannelFuture> activeConnections = new ArrayList<>();

        try {
            Bootstrap b = new Bootstrap();
            b.group(sharedGroup)
                    .channel(NioSocketChannel.class)
                    .handler(new BoilerClientInitializer());

            log.info("Starting load test: {} connections to {}:{}", totalConnections, host, port);

            for (int i = 1; i <= totalConnections; i++) {
                ChannelFuture future = b.connect(host, port);
                activeConnections.add(future);

                if (i % 500 == 0) {
                    log.info("Successfully initiated {} connections...", i);
                }

                // Small delay to prevent local port exhaustion and simulate realistic ramp-up
                Thread.sleep(delayBetweenConnectionsMs);
            }

            log.info("All {} connections initiated. Keeping them alive. Press Ctrl+C to stop.", totalConnections);

            // Wait for all connections to close (which won't happen unless the server drops them or you stop the process)
            for (ChannelFuture future : activeConnections) {
                future.channel().closeFuture().sync();
            }

        } catch (InterruptedException e) {
            log.error("Load test interrupted: {}", e.getMessage());
            Thread.currentThread().interrupt();
        } finally {
            log.info("Shutting down client threads...");
            sharedGroup.shutdownGracefully();
        }
    }

    public static void main(String[] args) {
        // Target host, target port, total clients, delay in milliseconds between each connection
        int totalClients = 10000; // Simulating 10,000 boilers
        int rampUpDelay = 2;      // 2ms delay = ~500 new connections per second

        new BoilerLoadTester("127.0.0.1", 9090, totalClients, rampUpDelay).startLoadTest();
    }
}
