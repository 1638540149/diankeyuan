package com.wy.dataplayback.utils.netty;


import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import org.springframework.stereotype.Component;

@Component
public class NettyClient {
    private String host;
    private int port;

    private NettyClient() {
    }

    public NettyClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    private EventLoopGroup workerGroup = new NioEventLoopGroup();
    private Channel channel = null;

    public void start() throws InterruptedException {
        Bootstrap bootstrap = new Bootstrap();
        bootstrap.group(workerGroup)
                .channel(NioSocketChannel.class)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel socketChannel) throws Exception {
                        socketChannel.pipeline().addLast(new StringEncoder(), new StringDecoder(), new SimpleClientHandler());
                    }
                });

        ChannelFuture channelFuture = bootstrap.connect(host, port).sync();
        if (channelFuture.isSuccess()) {
            channel = channelFuture.channel();
//            System.out.println("Netty客户端启动成功，连接的服务端地址为：" + channel.remoteAddress());
        }
    }

    public void stop() {
        workerGroup.shutdownGracefully();
    }

    public Channel getChannel() {
        if (channel == null) {
            try {
                start();
                channel = getChannel();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        return channel;
    }
}