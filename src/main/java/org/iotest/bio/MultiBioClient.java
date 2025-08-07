package org.iotest.bio;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;

public class MultiBioClient {

    public static void main(String[] args) throws InterruptedException {
        // 这里启动两个线程来连接服务端
        Thread orange = new Thread(() -> {
            try {
                sendHello();
            } catch (IOException e) {
                throw new RuntimeException(e);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }, "orange");

        Thread apple = new Thread(() -> {
            try {
                sendHello();
            } catch (IOException e) {
                throw new RuntimeException(e);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }, "apple");

        orange.start();
        apple.start();
        orange.join();
        apple.join();
    }

    private static void sendHello() throws IOException, InterruptedException {
        Socket socket = new Socket();
        socket.connect(new InetSocketAddress("localhost", 8080));
        OutputStream outputStream = socket.getOutputStream();
        for (int i = 0; i < 10; i++) {
            outputStream.write(("hello from " + Thread.currentThread().getName()+ " [" + i + "]").getBytes());
            outputStream.flush();
        }
        // 先休眠一分钟，再关闭连接，这样下一个客户端一直连接不上服务端，也就得不到服务
        Thread.sleep(60 * 1000);
        socket.close();
    }
}
