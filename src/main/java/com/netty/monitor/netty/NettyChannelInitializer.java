package com.netty.monitor.netty;

import com.netty.monitor.handler.TelemetryGatewayHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NettyChannelInitializer extends ChannelInitializer<SocketChannel> {

    private final TelemetryGatewayHandler telemetryGatewayHandler;

    @Override
    protected void initChannel(SocketChannel ch) {
        ch.pipeline()
                // 1. Decode raw bytes into BoilerTelemetryDto (You will implement this based on your protocol)
                // .addLast(new YourCustomBinaryDecoder())

                // 2. Track connections and filter keywords
                .addLast(telemetryGatewayHandler);

        // 3. Add your Core RPC Handler here for final processing
        // .addLast(new RpcExecutionHandler());
    }
}