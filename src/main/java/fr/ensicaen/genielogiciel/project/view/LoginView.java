package fr.ensicaen.genielogiciel.project.view;

import fr.ensicaen.genielogiciel.project.presenter.ILoginView;
import fr.ensicaen.genielogiciel.project.presenter.Presenter;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;

public final class LoginView implements ILoginView {
    private static final String LANG_FR = "Français";
    private static final String LANG_EN = "English";

    private Presenter _presenter;
    private Stage _stage;
    @FXML
    private Label _loginLabel;
    @FXML
    private TextField _nickName;
    @FXML
    private Label _machineCountLabel;
    @FXML
    private TextField _nbMachine;
    @FXML
    private Label _ruleLabel;
    @FXML
    private ComboBox<String> _ruleComboBox;
    @FXML
    private Label _languageLabel;
    @FXML
    private ComboBox<String> _languageComboBox;
    @FXML
    private Button _launchButton;
    @FXML
    private Label _errorMessage;

    @FXML
    public void initialize() {
        _languageComboBox.getItems().addAll(LANG_FR, LANG_EN);
        String currentLang = Locale.getDefault().getLanguage();
        _languageComboBox.setValue("en".equals(currentLang) ? LANG_EN : LANG_FR);
        _languageComboBox.setOnAction(event -> onLanguageChanged());

        _nbMachine.setText("7");
        _ruleComboBox.getItems().addAll("R1", "R2", "R3", "R4", "R5");
        _ruleComboBox.setValue("R1");
    }

    public void setPresenter( Presenter presenter ) {
        _presenter = presenter;
    }

    public void show() {
        _stage.show();
    }

    @Override
    public void close() {
        _stage.close();
    }

    @Override
    public void displayError( String message ) {
        if (_errorMessage != null) {
            _errorMessage.setText(message);
        }
    }

    @FXML
    private void onClickOnStartGame() {
        _presenter.start(_nickName.getText(), _nbMachine.getText(), _ruleComboBox.getValue());
    }

    private void onLanguageChanged() {
        String selected = _languageComboBox.getValue();
        Locale locale = LANG_EN.equals(selected) ? Locale.ENGLISH : Locale.FRENCH;
        if (_presenter != null) {
            _presenter.changeLanguage(locale);
        } else {
            L10n.setLocale(locale);
        }
        updateTexts();
    }

    private void updateTexts() {
        if (_stage != null) {
            _stage.setTitle(L10n.getString("project.title"));
        }
        _loginLabel.setText(L10n.getString("login.message.text"));
        _machineCountLabel.setText(L10n.getString("machine.count.text"));
        _ruleLabel.setText(L10n.getString("login.rule.text"));
        _languageLabel.setText(L10n.getString("login.language.text"));
        _launchButton.setText(L10n.getString("launch.button.text"));
        if (_errorMessage != null && !_errorMessage.getText().isEmpty()) {
            _errorMessage.setText("");
        }
    }

    public static class LoginViewFactory {
        private LoginViewFactory() {
            // Factory class as Utility class where the constructor is private
        }

        public static LoginView createView( Stage primaryStage ) throws IOException {
            FXMLLoader loader = new FXMLLoader(LoginView.class.getResource("LoginDialog.fxml"), L10n.getMessageBundle());
            Parent root = loader.load();
            LoginView view = loader.getController();
            Scene scene = new Scene(root);
            view._stage = primaryStage;
            primaryStage.setScene(scene);
            return view;
        }
    }
}