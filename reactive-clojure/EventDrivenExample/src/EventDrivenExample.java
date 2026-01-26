import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class EventDrivenExample {

    public static void main(String[] args) {
        JFrame frame = new JFrame("Event-Driven Example");
        JButton button = new JButton("Click Me!");
        JLabel label = new JLabel("Waiting for event...");

        // Add an explicit event listener
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Imperative code: defines **how** to handle the event.
                System.out.println("Event occurred: Button clicked.");
                String data = fetchData();
                // Manually update the label
                label.setText(data);
            }
        });

        // ... (GUI setup code) ...
    }

    private static String fetchData() {
        // Simulate a data fetch operation
        return "Data fetched at " + System.currentTimeMillis();
    }
}
