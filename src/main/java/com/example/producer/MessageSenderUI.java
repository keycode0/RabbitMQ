package com.example.producer;

import com.example.config.RabbitMQConfig;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.MessageProperties;

import javax.swing.*;
import java.awt.*;
import java.nio.charset.StandardCharsets;

public class MessageSenderUI extends JFrame {

    private final JTextField txtCedula = new JTextField();
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtDireccion = new JTextField();
    private final JLabel lblEstado = new JLabel("Listo");

    public MessageSenderUI() {
        setTitle("Producer - MessageSender");
        setSize(360,200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(4,2,5,8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Cédula:"));     form.add(txtCedula);
        form.add(new JLabel("Nombre:"));     form.add(txtNombre);
        form.add(new JLabel("Dirección:"));  form.add(txtDireccion);

        JButton btnEnviar = new JButton("Enviar mensaje");
        btnEnviar.addActionListener(e -> enviar());
        form.add(btnEnviar);
        form.add(lblEstado);

        add(form);
    }

    private void enviar() {
        String cedula = txtCedula.getText().trim();
        String nombre = txtNombre.getText().trim();
        String direccion = txtDireccion.getText().trim();

        if (cedula.isEmpty() || nombre.isEmpty() || direccion.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.");
            return;
        }

        new Thread(() -> {
            try (Connection c = RabbitMQConfig.createFactory().newConnection();
                 Channel ch = c.createChannel()) {
                ch.queueDeclare(RabbitMQConfig.QUEUE, true, false, false, null);

                String json = "{\"cedula\":\""    + cedula    + "\","
                        + "\"nombre\":\""     + nombre    + "\","
                        + "\"direccion\":\"" + direccion + "\"}";

                ch.basicPublish("", RabbitMQConfig.QUEUE,
                        MessageProperties.PERSISTENT_TEXT_PLAIN,
                        json.getBytes(StandardCharsets.UTF_8));

                SwingUtilities.invokeLater(() -> {
                    lblEstado.setText("Enviado OK");
                    txtCedula.setText(""); txtNombre.setText(""); txtDireccion.setText("");
                    txtCedula.requestFocus();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> lblEstado.setText("Error: " + ex.getMessage()));
            }
        }).start();
    }

}
