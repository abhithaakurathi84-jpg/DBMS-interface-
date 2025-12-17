package gui;

import javax.swing.*;
import java.awt.*;

public class DestinationDetailsDialog extends JDialog {

    public DestinationDetailsDialog(Frame parent, String name, String country,
                                    String description, String bestSeason, String rating) {

        super(parent, "Destination Details", true);
        setSize(500, 350);
        setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Name
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Destination Name:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(name), gbc);

        // Country
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Country:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(country), gbc);

        // Best Season
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Best Season:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(bestSeason), gbc);

        // Rating
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Rating:"), gbc);
        gbc.gridx = 1;
        panel.add(new JLabel(rating + " / 5"), gbc);

        // ✅ Description (non-editable, wrapped label)
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Description:"), gbc);

        gbc.gridx = 1;
        JLabel descLabel = new JLabel("<html><p style='width:250px;'>" + description + "</p></html>");
        descLabel.setVerticalAlignment(SwingConstants.TOP);

        panel.add(descLabel, gbc);

        // Close button
        JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());
        gbc.gridx = 1; gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(close, gbc);

        add(panel);
    }
}
