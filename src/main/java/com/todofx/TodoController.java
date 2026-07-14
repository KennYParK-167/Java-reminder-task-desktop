package com.todofx;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class TodoController {

    @FXML private TextField titleInput;
    @FXML private TextField descInput;
    @FXML private VBox taskContainer;
    @FXML private Label statsLabel;

    private final File saveFile = new File("tasks.txt");

    @FXML
    public void initialize() {

        loadTasks();
        updateStats();
    }

    @FXML
    private void handleAddTask() {

        String title = titleInput.getText().trim();
        String desc = descInput.getText().trim();

        if (!title.isEmpty()) {
            createTaskNode(title, desc, false);
            titleInput.clear();
            descInput.clear();
            
            saveTasks();
            updateStats();
        }
    }

    @FXML
    private void handleDeleteChecked() {

        List<HBox> toRemove = new ArrayList<>();
        
        for (javafx.scene.Node node : taskContainer.getChildren()) {
            if (node instanceof HBox) {
                HBox taskBox = (HBox) node;
                
                CheckBox cb = (CheckBox) taskBox.getChildren().get(1); 
                if (cb.isSelected()) {
                    toRemove.add(taskBox);
                }
            }
        }

        taskContainer.getChildren().removeAll(toRemove);
        
        saveTasks();
        updateStats();
    }

    private void createTaskNode(String title, String desc, boolean isChecked) {
        HBox taskBox = new HBox();
        taskBox.getStyleClass().add("task-box");
        taskBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        VBox textContainer = new VBox();
        textContainer.setSpacing(4);
        HBox.setHgrow(textContainer, Priority.ALWAYS);

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("task-title");
        
        Label descLabel = new Label(desc.isEmpty() ? "Aucune description" : desc);
        descLabel.getStyleClass().add("task-desc");

        textContainer.getChildren().addAll(titleLabel, descLabel);

        CheckBox checkBox = new CheckBox();
        checkBox.getStyleClass().add("task-checkbox");
        checkBox.setSelected(isChecked);
        
        checkBox.setOnAction(e -> saveTasks());

        taskBox.getChildren().addAll(textContainer, checkBox);
        
        taskContainer.getChildren().add(taskBox);
    }

    private void updateStats() {
        int count = taskContainer.getChildren().size();
        statsLabel.setText(count + " tâche(s)");
    }

    // SAVE FUNC.
    private void saveTasks() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(saveFile))) {
            for (javafx.scene.Node node : taskContainer.getChildren()) {
                if (node instanceof HBox) {
                    HBox taskBox = (HBox) node;
                    
                    VBox textContainer = (VBox) taskBox.getChildren().get(0);
                    Label titleLabel = (Label) textContainer.getChildren().get(0);
                    Label descLabel = (Label) textContainer.getChildren().get(1);
                    CheckBox cb = (CheckBox) taskBox.getChildren().get(1);

                    writer.write(titleLabel.getText() + ";;;" + descLabel.getText() + ";;;" + cb.isSelected());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de la sauvegarde : " + e.getMessage());
        }
    }

    private void loadTasks() {
        if (!saveFile.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(saveFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] tokens = line.split(";;;");
                if (tokens.length >= 3) {
                    String title = tokens[0];
                    String desc = tokens[1];
                    boolean isChecked = Boolean.parseBoolean(tokens[2]);
                    
                    createTaskNode(title, desc, isChecked);
                }
            }
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement des tâches : " + e.getMessage());
        }
    }
}