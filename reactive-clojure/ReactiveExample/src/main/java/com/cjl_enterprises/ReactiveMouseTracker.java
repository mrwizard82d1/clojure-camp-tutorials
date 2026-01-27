package com.cjl_enterprises;
import reactor.core.publisher.Flux;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.util.concurrent.atomic.AtomicReference;

public class ReactiveMouseTracker extends JFrame {

    private final JLabel coordinatesLabel;

    public ReactiveMouseTracker() {
        setTitle("Reactive Mouse Tracker");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(400, 300));
        panel.setBackground(Color.LIGHT_GRAY);
        add(panel, BorderLayout.CENTER);

        coordinatesLabel = new JLabel("Mouse coordinates: (0, 0)");
        coordinatesLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(coordinatesLabel, BorderLayout.SOUTH);

        // 1. Create a reactive stream (Flux) of MouseEvents
        Flux<MouseEvent> mouseMovement = Flux.create(emitter -> {
            MouseMotionListener motionListener = new MouseMotionListener() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    // Emit the event to the stream
                    emitter.next(e);
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    // Emit dragged events as well if needed
                    emitter.next(e);
                }
            };
            // Add the listener to the panel
            panel.addMouseMotionListener(motionListener);
            // Clean up listener if the stream is cancelled
            emitter.onDispose(() -> panel.removeMouseMotionListener(motionListener));
        });

        // 2. Subscribe to the stream and update the UI
        mouseMovement
                .map(e -> "Mouse coordinates: (" + e.getX() + ", " + e.getY() + ")")
                .subscribe(coordinatesLabel::setText);

        // Ensure UI updates happen on the Event Dispatch Thread (EDT)
        // Project Reactor generally handles threading well, but Swing components must be updated on the EDT.
        // The above subscription is fine as it's initiated from the EDT.
    }

    public static void main(String[] args) {
        // Run the Swing application on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            ReactiveMouseTracker tracker = new ReactiveMouseTracker();
            tracker.setVisible(true);
        });
    }
}
