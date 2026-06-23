package com.example;

import com.example.consumer.MessageReceiverUI;
import com.example.producer.MessageSenderUI;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MessageSenderUI().setVisible(true);
            new MessageReceiverUI().setVisible(true);
        });
    }
}
