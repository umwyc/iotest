package org.iotest.nio;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.util.Iterator;

public class NioServer {

    public static void main(String[] args) throws IOException {
        Selector selector = Selector.open();
        ServerSocketChannel serverSocketChannel = ServerSocketChannel.open();
        serverSocketChannel.bind(new InetSocketAddress("localhost", 8080));
        serverSocketChannel.configureBlocking(false);   // 设置IO模式为非阻塞模式
        serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT); // 将 IO 通道注册到多路复用器中
        System.out.println("服务器启动");

        while (true) {
            selector.select();  // 阻塞等待IO事件发生
            Iterator<SelectionKey> iterator = selector.selectedKeys().iterator();

            while (iterator.hasNext()) {    // 遍历多路复用器中被触发的事件
                SelectionKey selectionKey = iterator.next();
                iterator.remove();

                if (selectionKey.isAcceptable()) {  // 连接事件
                    ServerSocketChannel channel = (ServerSocketChannel)selectionKey.channel();
                    SocketChannel client = channel.accept();
                    System.out.println("客户端" + client.getRemoteAddress() + "已连接");
                    client.configureBlocking(false);    // 设置IO模式为非阻塞模式
                    client.register(selector, SelectionKey.OP_READ);    // 将 IO 通道注册到多路复用器
                } else if (selectionKey.isReadable()) { // 读事件
                    SocketChannel channel = (SocketChannel)selectionKey.channel();
                    ByteBuffer byteBuffer = ByteBuffer.allocate(20);
                    int length = channel.read(byteBuffer);
                    if (length == -1) {
                        System.out.println("客户端" + channel.getRemoteAddress() + "已断开");
                        channel.close();
                    } else {
                        byteBuffer.flip();
                        byte[] buffer = new byte[byteBuffer.remaining()];
                        byteBuffer.get(buffer);
                        String message = new String(buffer);
                        System.out.println(message);
                    }
                }
            }
        }

    }
}
