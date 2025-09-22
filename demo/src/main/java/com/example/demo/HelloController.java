package com.example.demo;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

public class HelloController {

    @FXML
    private TableView<MyTask> taskTable;

    @FXML
    private TableColumn<MyTask, Boolean> completedColumn;

    @FXML
    private TableColumn<MyTask, LocalDate> dueDateColumn;

    @FXML
    private TableColumn<MyTask, Priority> priorityColumn;

    @FXML
    private TableColumn<MyTask, String> assignedUserColumn;

    @FXML
    private DatePicker dueDatePicker;

    @FXML
    private ComboBox<Priority> priorityComboBox;

    @FXML
    private ComboBox<String> assignedUserComboBox;

    @FXML
    private TextField titleField;

    @FXML
    private TextArea descField;

    private ObservableList<MyTask> tasks = FXCollections.observableArrayList();
    private ObservableList<String> users = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        completedColumn.setCellValueFactory(new PropertyValueFactory<>("completed"));
        dueDateColumn.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        priorityColumn.setCellValueFactory(new PropertyValueFactory<>("priority"));
        assignedUserColumn.setCellValueFactory(new PropertyValueFactory<>("assignedUser"));
        priorityComboBox.setItems(FXCollections.observableArrayList(Priority.values()));

        loadUsers();
        assignedUserComboBox.setItems(users);

        taskTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && taskTable.getSelectionModel().getSelectedItem() != null) {
                showTaskDetails(event);
            }
        });

        loadTasks();

        dueDateColumn.setCellFactory(column -> new TableCell<MyTask, LocalDate>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    MyTask task = getTableView().getItems().get(getIndex());
                    if (task.isCompleted()) {
                        setStyle("-fx-background-color: #69ef69;");
                    } else if (item.isBefore(LocalDate.now())) {
                        setStyle("-fx-background-color: #e86d6d;");
                    } else {
                        setStyle("-fx-background-color: #e4e475;");
                    }
                }
            }
        });
    }

    @FXML
    public void addTask(ActionEvent event) {
        String title = titleField.getText();
        String description = descField.getText();
        LocalDate dueDate = dueDatePicker.getValue();
        Priority priority = priorityComboBox.getValue();
        String assignedUser = assignedUserComboBox.getValue();

        if (!title.isEmpty() && !description.isEmpty() && dueDate != null && priority != null && assignedUser != null) {
            MyTask newTask = new MyTask(0, title, description, false, dueDate, priority, assignedUser);
            saveTask(newTask);
            loadTasks();
            clearFields();
        } else {
            showAlert(Alert.AlertType.WARNING, "Incomplete Task", "Please fill in all fields.");
        }
    }

    @FXML
    private void editTask(ActionEvent event) {
        MyTask selectedTask = taskTable.getSelectionModel().getSelectedItem();
        if (selectedTask != null) {
            String title = titleField.getText();
            String description = descField.getText();
            LocalDate dueDate = dueDatePicker.getValue();
            Priority priority = priorityComboBox.getValue();
            String assignedUser = assignedUserComboBox.getValue();

            if (!title.isEmpty() && !description.isEmpty() && dueDate != null && priority != null && assignedUser != null) {
                selectedTask.setTitle(title);
                selectedTask.setDescription(description);
                selectedTask.setDueDate(dueDate);
                selectedTask.setPriority(priority);
                selectedTask.setAssignedUser(assignedUser);

                updateTask(selectedTask);
                loadTasks();
                clearFields();
            } else {
                showAlert(Alert.AlertType.WARNING, "Incomplete Task", "Please fill in all fields.");
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "No Task Selected", "Please select a task to edit.");
        }
    }

    @FXML
    public void clearFields() {
        titleField.clear();
        descField.clear();
        dueDatePicker.setValue(null);
        priorityComboBox.setValue(null);
        assignedUserComboBox.setValue(null);
    }

    @FXML
    public void deleteTask(ActionEvent event) {
        MyTask selectedTask = taskTable.getSelectionModel().getSelectedItem();
        if (selectedTask != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Deletion");
            alert.setHeaderText("Delete Task");
            alert.setContentText("Are you sure you want to delete this task?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                deleteTask(selectedTask);
                loadTasks();
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "No Task Selected", "Please select a task to delete.");
        }
    }

    @FXML
    private void handleCompleteButtonAction(ActionEvent event) {
        MyTask selectedTask = taskTable.getSelectionModel().getSelectedItem();
        if (selectedTask != null) {
            selectedTask.setCompleted(!selectedTask.isCompleted());
            updateTask(selectedTask);
            taskTable.refresh();
        }
    }

    private void updateTask(MyTask task) {
        String sql = "UPDATE tasks SET title=?, description=?, completed=?, due_date=?, priority=?, assigned_user=? WHERE id=?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setBoolean(3, task.isCompleted());
            pstmt.setObject(4, task.getDueDate());
            pstmt.setString(5, task.getPriority().name());
            pstmt.setString(6, task.getAssignedUser());
            pstmt.setInt(7, task.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void saveTask(MyTask task) {
        String sql = "INSERT INTO tasks (title, description, completed, due_date, priority, assigned_user) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setBoolean(3, task.isCompleted());
            pstmt.setObject(4, task.getDueDate());
            pstmt.setString(5, task.getPriority().name());
            pstmt.setString(6, task.getAssignedUser());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void deleteTask(MyTask task) {
        String sql = "DELETE FROM tasks WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, task.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadTasks() {
        tasks.clear();
        String sql = "SELECT * FROM tasks";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String title = rs.getString("title");
                String description = rs.getString("description");
                boolean completed = rs.getBoolean("completed");
                LocalDate dueDate = rs.getObject("due_date", LocalDate.class);
                Priority priority = Priority.valueOf(rs.getString("priority"));
                String assignedUser = rs.getString("assigned_user");

                MyTask task = new MyTask(id, title, description, completed, dueDate, priority, assignedUser);
                tasks.add(task);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        taskTable.setItems(tasks);
    }

    private void loadUsers() {
        users.clear();
        String sql = "SELECT username FROM users";  // Assuming you have a 'users' table with a 'username' column
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String username = rs.getString("username");
                users.add(username);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    private void showTaskDetails(MouseEvent event) {
        MyTask selectedTask = taskTable.getSelectionModel().getSelectedItem();
        if (selectedTask != null) {
            titleField.setText(selectedTask.getTitle());
            descField.setText(selectedTask.getDescription());
            dueDatePicker.setValue(selectedTask.getDueDate());
            priorityComboBox.setValue(selectedTask.getPriority());
            assignedUserComboBox.setValue(selectedTask.getAssignedUser());
        } else {
            showAlert(Alert.AlertType.WARNING, "No Task Selected", "Please select a task to view its details.");
        }
    }
}
