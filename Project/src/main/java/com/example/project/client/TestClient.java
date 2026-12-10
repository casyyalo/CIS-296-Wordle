package com.example.project.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;


/** A simple console client for testing the server without the GUI, this runs twice */

public class TestClient {

    public static void main(String[] args) {
        String host = "localhost";
        int port = 12900;

        Scanner keyboard = new Scanner(System.in);
        System.out.print("Enter your username: ");
        String username = keyboard.nextLine().trim();

        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            System.out.println("Connected to server at " + host + ":" + port);

            out.println("JOIN|" + username);
            System.out.println("Sent: JOIN|" + username);

            // Print everything the server sends until it closes the connection
            String line;
            while ((line = in.readLine()) != null) {
                System.out.println("Server: " + line);
            }
            System.out.println("Server closed the connection.");

        } catch (IOException e) {
            System.out.println("Could not connect to server: " + e.getMessage());
        }
    }
}
