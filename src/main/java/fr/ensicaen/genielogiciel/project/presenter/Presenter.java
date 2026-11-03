package fr.ensicaen.genielogiciel.project.presenter;

import fr.ensicaen.genielogiciel.project.view.ImageViewer;
import fr.ensicaen.genielogiciel.project.view.L10n;
import fr.ensicaen.genielogiciel.project.view.LoginView;
import javafx.scene.image.Image;

import java.io.IOException;
import java.io.InputStream;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

public final class Presenter {
    private String _nickname;
    private ILoginView _loginView;
    private ImageViewer _view;
    private int stock = 10;
    private int processed = 0;
    private Timeline machine;

    public Presenter() {
        _nickname = "";
    }

    public void setLoginView( LoginView loginView ) {
        _loginView = loginView;
    }

    public void start( String nickname ) {
        if (nickname.isEmpty()) {
            _loginView.displayError(L10n.getString("error.nickname"));
        } else {
            _loginView.close();
            _nickname = nickname;
            try {
                ImageViewer view = ImageViewer.ImageViewerFactory.createView();
                view.setPresenter(this);
                setView(view);
                view.setTitle(_nickname);
                view.show();
                processStock();
            } catch (IOException ignored) {
                // Nothing to do
            }
        }
    }

    public void setView( ImageViewer view ) {
        _view = view;
    }

    public void exitApplication() {
        System.exit(0);
    }

    public void displayImage() {
        InputStream resourceAsStream = getClass().getResourceAsStream("/fr/ensicaen/genielogiciel/project/images/image.png");
        if (resourceAsStream != null) {
            Image image = new Image(resourceAsStream);
            _view.displayImage(image);
        }
    }

    public String getUsername() {
        return _nickname;
    }

    public void processStock() {
        if (stock == 0) {
            updateView("Waiting");
            return;
        }

        updateView("Processing");

        machine = new Timeline(new KeyFrame(Duration.seconds(2), event -> {
            stock--;
            processed++;
            if (stock == 0) {
                machine.stop();
                updateView("Waiting");
                return;
            }
            updateView("Processing");
        }));
        machine.setCycleCount(Timeline.INDEFINITE);
        machine.play();
    }

    private void updateView(String status) {
        _view.updateMachine(stock, processed, status);
    }
}