import java.net.*;
import java.util.*;

public class Server {

    static char[] board = {' ', ' ', ' ', ' ', ' ', ' ', ' ', ' ', ' '};
    static List<InetSocketAddress> players = new ArrayList<>();
    static int currentPlayer = 0;

    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket(1234);
        byte[] buffer = new byte[1024];

        System.out.println("Server started... Waiting for players");

        // Wait for 2 players
        while (players.size() < 2) {
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            socket.receive(packet);

            InetSocketAddress clientAddr =
                    new InetSocketAddress(packet.getAddress(), packet.getPort());

            if (!players.contains(clientAddr)) {
                players.add(clientAddr);
                System.out.println("Player connected: " + clientAddr);
            }
        }

        sendToAll(socket, "Game Start! Player X goes first");

        while (true) {
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            socket.receive(packet);

            String msg = new String(packet.getData(), 0, packet.getLength());
            InetSocketAddress sender =
                    new InetSocketAddress(packet.getAddress(), packet.getPort());

            if (!sender.equals(players.get(currentPlayer))) {
                send(socket, "Not your turn!", sender);
                continue;
            }

            int move = Integer.parseInt(msg);

            if (move < 0 || move > 8 || board[move] != ' ') {
                send(socket, "Invalid move!", sender);
                continue;
            }

            char symbol = (currentPlayer == 0) ? 'X' : 'O';
            board[move] = symbol;

            sendToAll(socket, getBoard());

            if (checkWin(symbol)) {
                sendToAll(socket, "Player " + symbol + " wins!");
                break;
            }

            currentPlayer = 1 - currentPlayer;
        }

        socket.close();
    }

    static void send(DatagramSocket socket, String msg, InetSocketAddress addr) throws Exception {
        byte[] data = msg.getBytes();
        DatagramPacket packet = new DatagramPacket(
                data, data.length, addr.getAddress(), addr.getPort());
        socket.send(packet);
    }

    static void sendToAll(DatagramSocket socket, String msg) throws Exception {
        for (InetSocketAddress p : players) {
            send(socket, msg, p);
        }
    }

    static String getBoard() {
        return "\n" +
                board[0] + "|" + board[1] + "|" + board[2] + "\n" +
                "-+-+-\n" +
                board[3] + "|" + board[4] + "|" + board[5] + "\n" +
                "-+-+-\n" +
                board[6] + "|" + board[7] + "|" + board[8] + "\n";
    }

    static boolean checkWin(char s) {
        int[][] winPos = {
                {0,1,2},{3,4,5},{6,7,8},
                {0,3,6},{1,4,7},{2,5,8},
                {0,4,8},{2,4,6}
        };

        for (int[] w : winPos) {
            if (board[w[0]] == s && board[w[1]] == s && board[w[2]] == s)
                return true;
        }
        return false;
    }
}