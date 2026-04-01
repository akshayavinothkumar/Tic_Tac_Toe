import java.net.*;
import java.util.Scanner;

public class Client {

    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket();
        InetAddress serverAddress = InetAddress.getByName("localhost");
        int serverPort = 1234;

        Scanner sc = new Scanner(System.in);

        byte[] buffer = new byte[1024];

        // Send initial connection message
        socket.send(new DatagramPacket("JOIN".getBytes(), 4, serverAddress, serverPort));

        // Thread to receive messages
        new Thread(() -> {
            try {
                while (true) {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);
                    String msg = new String(packet.getData(), 0, packet.getLength());
                    System.out.println(msg);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();

        // Sending moves
        while (true) {
            System.out.print("Enter position (0-8): ");
            String input = sc.nextLine();

            byte[] data = input.getBytes();
            DatagramPacket packet =
                    new DatagramPacket(data, data.length, serverAddress, serverPort);
            socket.send(packet);
        }
    }
}