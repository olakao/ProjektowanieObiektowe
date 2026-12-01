package app;

import counters.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CounterApp implements ActionListener, CounterListener {

    record Reading(Counter counter, int value) {}

    JFrame frame = new JFrame("Licznik");
    JButton button = new JButton("Kliknij!");
    JLabel label = new JLabel("0");
    JProgressBar progressBar = new JProgressBar(0, 20);
    JButton resetButton = new JButton("Reset");

    private final JButton rememberButton = new JButton("Zapamiętaj");

    private final DefaultListModel<Reading> history = new DefaultListModel<>();
    private final JList<Reading> historyList = new JList<>(history);

    JComboBox<Counter> counters = new JComboBox<>(
            new CounterListModel(new Counter[]{
                    new SimpleCounter(),
                    new SimpleCounter(),
                    new DoubleCounter(),
                    new OverflowCounter(),
                    new Beeping(new SimpleCounter()),
                    new Beeping(new DoubleCounter()),
                    new Beeping(new OverflowCounter()),
                    new Ticking(new SimpleCounter()),
                    new Ticking(new DoubleCounter()),
                    new Ticking(new OverflowCounter()),

//                  new Ticking(new Beeping(new OverflowCounter())),
//                  new Beeping(new Beeping(new DoubleCounter())),
            })
    );

    public static void main(String[] args) {
        new CounterApp().run();
    }

    void run() {
        JPanel controls = new JPanel();   // panel układający elementy w rzędzie
        controls.add(counters);
        controls.add(button);
        controls.add(resetButton);
        controls.add(rememberButton);
        controls.add(label);
        controls.add(progressBar);

        frame.setLayout(new BorderLayout());
        frame.add(controls, BorderLayout.NORTH);                       // u góry okna
        frame.add(new JScrollPane(historyList), BorderLayout.CENTER);  // reszta okna, z przewijaniem

        button.addActionListener(this);
        resetButton.addActionListener(this);
        rememberButton.addActionListener(this);

        // rejestrowanie aplikacji jako słuchacza każdego licznika
        for (int i = 0; i < counters.getItemCount(); i++) {
            counters.getItemAt(i).addListener(this);
        }

        // aktualizacja widoku po wybraniu innego licznika
        counters.addActionListener(e -> {
            Counter selected = (Counter) counters.getSelectedItem();
            if (selected != null) {
                updateView(selected);
            }
        });

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
    }

    // aktualizacja etykiety i paska postępu
    private void updateView(Counter counter) {
        int value = counter.currentValue();
        label.setText(Integer.toString(value));
        progressBar.setValue(value);
        frame.pack();
    }

    // aktualizacja widoku po zmianie wartości wybranego licznika
    @Override
    public void counterChanged(Counter source) {
        if (source == counters.getSelectedItem()) {
            updateView(source);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Counter counter = (Counter) counters.getSelectedItem();

        if (counter == null) {
            return;
        }

        if (e.getSource() == button) {
            counter.increase();
        } else if (e.getSource() == resetButton) {
            counter.reset();
        } else if (e.getSource() == rememberButton) {
            history.addElement(new Reading(counter, counter.currentValue()));
        }
    }
}
