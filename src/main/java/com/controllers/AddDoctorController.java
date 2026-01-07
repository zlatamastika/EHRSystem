package com.controllers;

// ПРАВИЛЬНЫЕ ИМПОРТЫ:
import com.models.Doctor;
import com.models.Specialization;
import com.models.Department;

import com.repositories.DataRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.*;        // для контролов
import javafx.scene.layout.*;         // для layout
import javafx.geometry.*;            // для позиционирования
import javafx.collections.*;         // для ObservableList


public class AddDoctorController {
    private DataRepository repository = DataRepository.getInstance();  // должно работать после исправления

    public AddDoctorController() {
        repository = DataRepository.getInstance();  // или new DataRepository()
    }

    @FXML private TextField lastNameField;
    @FXML private TextField firstNameField;
    @FXML private TextField emailField; // Изменено с middleNameField
    @FXML private ComboBox<Specialization> specializationComboBox; // Изменено с TextField
    @FXML private TextField cabinetField;
    @FXML private TextField scheduleField;
    @FXML private Spinner<Integer> experienceSpinner; // Добавлено
    @FXML private ComboBox<Department> departmentComboBox; // Добавлено

    private Stage dialogStage;
    private boolean okClicked = false;
    private DataRepository dataRepository;

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setDataRepository(DataRepository dataRepository) {
        this.dataRepository = dataRepository;
        initializeComboBoxes();
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    private void initializeComboBoxes() {
        // Заполняем комбобокс специализаций
        specializationComboBox.getItems().addAll(Specialization.values());
        specializationComboBox.setCellFactory(param -> new ListCell<Specialization>() {
            @Override
            protected void updateItem(Specialization specialization, boolean empty) {
                super.updateItem(specialization, empty);
                if (empty || specialization == null) {
                    setText(null);
                } else {
                    setText(specialization.getDescription());
                }
            }
        });
        specializationComboBox.setButtonCell(new ListCell<Specialization>() {
            @Override
            protected void updateItem(Specialization specialization, boolean empty) {
                super.updateItem(specialization, empty);
                if (empty || specialization == null) {
                    setText(null);
                } else {
                    setText(specialization.getDescription());
                }
            }
        });

        // Заполняем комбобокс отделений
        departmentComboBox.setItems(dataRepository.getDepartments());
        departmentComboBox.setCellFactory(param -> new ListCell<Department>() {
            @Override
            protected void updateItem(Department department, boolean empty) {
                super.updateItem(department, empty);
                if (empty || department == null) {
                    setText(null);
                } else {
                    setText(department.getName());
                }
            }
        });
        departmentComboBox.setButtonCell(new ListCell<Department>() {
            @Override
            protected void updateItem(Department department, boolean empty) {
                super.updateItem(department, empty);
                if (empty || department == null) {
                    setText(null);
                } else {
                    setText(department.getName());
                }
            }
        });

        // Настраиваем спиннер для опыта работы
        experienceSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 50, 5));
    }

    @FXML
    private void handleOk() {
        if (isInputValid()) {
            try {
                // Генерируем ID для нового врача
                long id = System.currentTimeMillis() % 100000;

                // Получаем данные из полей формы
                String firstName = firstNameField.getText();
                String lastName = lastNameField.getText();
                String email = emailField.getText();
                Specialization specialization = specializationComboBox.getValue();
                Department department = departmentComboBox.getValue();
                int yearsOfExperience = experienceSpinner.getValue();

                // Если email не заполнен, создаем автоматически
                if (email == null || email.isEmpty()) {
                    email = firstName.toLowerCase() + "." + lastName.toLowerCase() + "@hospital.com";
                }

                // Проверяем, что отделение выбрано
                if (department == null) {
                    showAlert("Ошибка", "Выберите отделение!");
                    return;
                }

                // Создаем врача с использованием правильного конструктора
                Doctor doctor = new Doctor(
                        id,
                        firstName,
                        lastName,
                        email,
                        specialization,
                        department.getId(),
                        yearsOfExperience
                );

                // Добавляем врача в репозиторий
                dataRepository.getDoctors().add(doctor);

                // Добавляем врача в отделение
                department.getDoctorIds().add(id);

                okClicked = true;
                dialogStage.close();

            } catch (Exception e) {
                showAlert("Ошибка", "Не удалось создать врача: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private boolean isInputValid() {
        String errorMessage = "";

        if (lastNameField.getText() == null || lastNameField.getText().isEmpty()) {
            errorMessage += "Фамилия не заполнена!\n";
        }
        if (firstNameField.getText() == null || firstNameField.getText().isEmpty()) {
            errorMessage += "Имя не заполнено!\n";
        }
        if (specializationComboBox.getValue() == null) {
            errorMessage += "Специализация не выбрана!\n";
        }
        if (departmentComboBox.getValue() == null) {
            errorMessage += "Отделение не выбрано!\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            showAlert("Пожалуйста, заполните обязательные поля", errorMessage);
            return false;
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}