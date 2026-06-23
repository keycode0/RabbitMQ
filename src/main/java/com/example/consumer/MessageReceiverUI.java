package com.example.consumer;

import com.example.config.RabbitMQConfig;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;

import javax.swing.*;
import java.awt.*;
import java.nio.charset.StandardCharsets;

public class MessageReceiverUI extends JFrame {

    private final JTextArea txtMensajes = new JTextArea();
    private final JButton btnIniciar = new JButton("Iniciar");
    private final JButton btnDetener = new JButton("Detener");

    private Connection connection;
    private Channel channel;

    public MessageReceiverUI() {
        setTitle("Consumidor - RabbitMQ");
        setSize(420,350);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        txtMensajes.setEditable(false);
        btnDetener.setEnabled(false);
        btnIniciar.addActionListener(e -> iniciar());
        btnDetener.addActionListener(e -> detener());

        JPanel btnPanel = new JPanel();
        btnPanel.add(btnIniciar);
        btnPanel.add(btnDetener);

        add(new JScrollPane(txtMensajes), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void iniciar() {
        btnIniciar.setEnabled(false);
        btnDetener.setEnabled(true);
        txtMensajes.append("Escuchando cola:" +RabbitMQConfig.QUEUE + "\n");

        new Thread(() -> {
            try {
                connection = RabbitMQConfig.createFactory().newConnection();
                channel    = connection.createChannel();
                channel.queueDeclare(RabbitMQConfig.QUEUE, true, false, false, null);

                channel.basicConsume(RabbitMQConfig.QUEUE, true,
                        (tag, delivery) -> {
                            String body = new String(delivery.getBody(), StandardCharsets.UTF_8);
                            SwingUtilities.invokeLater(() ->
                                    txtMensajes.append(
                                            "Cédula: "    + parseField(body, "cedula")    + "\n" +
                                                    "Nombre: "    + parseField(body, "nombre")    + "\n" +
                                                    "Dirección: " + parseField(body, "direccion") + "\n---\n"
                                    )
                            );
                        },
                        tag -> {}
                );

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() ->
                        txtMensajes.append("Error de conexión: " + ex.getMessage() + "\n"));
            }
        }).start();
    }

    private void detener() {
        try{
            if(channel != null) channel.close();
            if(connection != null) connection.close();
        } catch (Exception ignored) {}
        btnIniciar.setEnabled(true);
        btnDetener.setEnabled(false);
        txtMensajes.append("Escucha Detenida \n");

    }
    private String parseField(String json, String key) {
        String token = "\"" + key + "\":\"";
        int s = json.indexOf(token);
        if (s == -1) return "";
        s += token.length();
        int e = json.indexOf('"', s);
        return e == -1 ? "" : json.substring(s, e);
    }


}
