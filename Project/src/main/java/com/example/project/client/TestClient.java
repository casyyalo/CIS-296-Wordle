package com.example.project.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


// console-based client testing
//  type a 7-letter word and press Enter to send it as a guess.

public class TestClient {

    private static final int WORD_LENGTH = 7;
    private static final int MAX_ATTEMPTS = 6;

    // Each finished row of the board, like "(J) (O) (U?) .   ..."
    // Only the reader thread touches this list.
    private static final List<String> boardRows = new ArrayList<>();

    // The opponent's rows, colors only, like "(#)  (?)  .    ..."
    private static final List<String> opponentRows = new ArrayList<>();
    private static String opponentName = "Opponent";
    private static String opponentStatus = "";

    public static void main(String[] args) {
        String host = "localhost";
        int port = ServerConnection.DEFAULT_PORT;

        Scanner keyboard = new Scanner(System.in);
        System.out.print("Enter your username: ");
        String username = keyboard.nextLine().trim();

        // Server address: the IP of the computer running Server (run ipconfig there), or Enter for this computer
        System.out.print("Server address (press Enter for localhost): ");
        String address = keyboard.nextLine().trim();
        if (!address.isEmpty()) {
            host = address;
            // Also allow "192.168.1.5:12900"
            int colon = address.lastIndexOf(':');
            if (colon > 0) {
                host = address.substring(0, colon);
                try {
                    port = Integer.parseInt(address.substring(colon + 1));
                } catch (NumberFormatException e) {
                    System.out.println("Port must be a number, like 192.168.1.5:12900");
                    return;
                }
            }
        }

        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            System.out.println("Connected to server at " + host + ":" + port);

            out.println("JOIN|" + username);
            System.out.println("Sent: JOIN|" + username);

            // Background thread prints everything the server sends, so the main thread is free to wait for keyboard input
            Thread reader = new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) {
                        System.out.println("Server: " + line);
                        updateBoard(line);
                    }
                } catch (IOException e) {
                    // socket closed
                }
                System.out.println("Server closed the connection.");
                System.exit(0);
            });
            reader.setDaemon(true);
            reader.start();

            // Every line you type is sent as a guess
            while (keyboard.hasNextLine()) {
                String guess = keyboard.nextLine().trim();
                if (!guess.isEmpty()) {
                    out.println("GUESS|" + guess);
                }
            }

        } catch (IOException e) {
            System.out.println("Could not connect to " + host + ":" + port + ": " + e.getMessage());
            System.out.println("Is the Server running, and is the address right?");
        }
    }

    // Redraws the boards when the server starts a match, sends FEEDBACK, or sends an OPPONENT update.
    private static void updateBoard(String line) {
        String[] parts = line.split("\\|");
        if (parts[0].equals("START")) {
            boardRows.clear();
            opponentRows.clear();
            opponentStatus = "";
            printBoard();
        } else if (parts[0].equals("FEEDBACK") && parts.length >= 3) {
            boardRows.add(buildRow(parts[1], parts[2]));
            printBoard();
        } else if (parts[0].equals("OPPONENT") && parts.length >= 4) {
            // OPPONENT|name|guessNumber|codes
            opponentName = parts[1];
            opponentRows.add(buildOpponentRow(parts[3]));
            printBoard();
        } else if (parts[0].equals("OPPONENT_DONE") && parts.length >= 3) {
            // OPPONENT_DONE|name|SOLVED or OUT_OF_GUESSES
            opponentStatus = parts[2].equals("SOLVED") ? "(solved!)" : "(out of guesses)";
            printBoard();
        }
    }

    // Turns "GGYXXXX" into "(#)  (#)  (?)  .    ..." with no letters
    private static String buildOpponentRow(String codes) {
        String row = "";
        for (int i = 0; i < codes.length(); i++) {
            String cell;
            switch (codes.charAt(i)) {
                case 'G':
                    cell = "(#)";
                    break;
                case 'Y':
                    cell = "(?)";
                    break;
                default:
                    cell = ".";
            }
            row += String.format("%-5s", cell);
        }
        return row;
    }

    // Turns "JOURNEY" + "GGYXXXX" into "(J) (O) (U?) .   .   .   .   "
    private static String buildRow(String guess, String codes) {
        String row = "";
        for (int i = 0; i < guess.length() && i < codes.length(); i++) {
            char letter = guess.charAt(i);
            String cell;
            switch (codes.charAt(i)) {
                case 'G':
                    cell = "(" + letter + ")";
                    break;
                case 'Y':
                    cell = "(" + letter + "?)";
                    break;
                default:
                    cell = ".";
            }
            row += String.format("%-5s", cell);
        }
        return row;
    }

    private static void printBoard() {
        String emptyRow = "";
        for (int i = 0; i < WORD_LENGTH; i++) {
            emptyRow += String.format("%-5s", ".");
        }
        int columnWidth = WORD_LENGTH * 5 + 4;

        System.out.println();
        System.out.println("  " + padRight("You", columnWidth) + opponentName + " " + opponentStatus);
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            String mine = (i < boardRows.size()) ? boardRows.get(i) : emptyRow;
            String theirs = (i < opponentRows.size()) ? opponentRows.get(i) : emptyRow;
            System.out.println("  " + padRight(mine, columnWidth) + theirs);
        }
        System.out.println();
    }

    private static String padRight(String text, int width) {
        return String.format("%-" + width + "s", text);
    }
}
