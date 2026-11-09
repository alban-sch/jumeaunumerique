package fr.ensicaen.genielogiciel.project.presenter;

import fr.ensicaen.genielogiciel.project.model.ChaineProduction;
import fr.ensicaen.genielogiciel.project.model.Controleur;
import fr.ensicaen.genielogiciel.project.model.Stock;
import fr.ensicaen.genielogiciel.project.view.ImageViewer;
import fr.ensicaen.genielogiciel.project.view.L10n;
import fr.ensicaen.genielogiciel.project.view.LoginView;
import javafx.scene.image.Image;

import java.io.IOException;
import java.io.InputStream;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.util.Duration;

import java.io.IOException;
import java.io.InputStream;

public final class Presenter {
    private String _nickname;
    private ILoginView _loginView;
    private ImageViewer _view;
    private Timeline _simulationTimer;
    private ChaineProduction _chaine;
    private Controleur _controleur;
    private int stock = 10;
    private int processed = 0;
    private Timeline machineTimeline;

    private MachineM1 machine;
    private RobotMobile robot;
    private StockBrut SBrut;
    private StockFini SFini;


    public Presenter() {
        _nickname = "";
    }

    public Presenter(MachineM1 machine, RobotMobile robot, StockBrut SBrut, StockFini SFini) {
        this.machine = machine;
        this.robot = robot;
        this.SBrut = SBrut;
        this.SFini = SFini;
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
        _chaine = new ChaineProduction();
        _chaine.initialiserConfigurationC1();
        _controleur = new Controleur(_chaine, _chaine.getRobot());

        updateView("Initialisé (Tick 0)");

        _simulationTimer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            _controleur.avancerUnTick();
            String etat = "Tick " + _controleur.getTempsGlobal()
                    + " | Robot pos : " + _chaine.getRobot().getPosition();
            updateView(etat);
        }));
        _simulationTimer.setCycleCount(Timeline.INDEFINITE);
        _simulationTimer.play();
    }

    private void updateView( String status ) {
        int totalStockBrut = _chaine.getStocksBruts().stream().mapToInt(Stock::getTaille).sum();
        int totalStockFini = _chaine.getStocksFinis().stream().mapToInt(Stock::getTaille).sum();
        _view.updateMachine(totalStockBrut, totalStockFini, status);
    }
}