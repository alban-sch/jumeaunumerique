package fr.ensicaen.genielogiciel.project.presenter;

import fr.ensicaen.genielogiciel.project.model.ChaineProduction;
import fr.ensicaen.genielogiciel.project.model.AbstractMachine;
import fr.ensicaen.genielogiciel.project.model.Controleur;
import fr.ensicaen.genielogiciel.project.model.Stock;
import fr.ensicaen.genielogiciel.project.view.ImageViewer;
import fr.ensicaen.genielogiciel.project.view.L10n;
import fr.ensicaen.genielogiciel.project.view.LoginView;
import javafx.animation.KeyFrame;
import java.util.Locale;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.util.Duration;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public final class Presenter {
    private String _nickname;
    private ILoginView _loginView;
    private ImageViewer _view;
    private Timeline _simulationTimer;
    private ChaineProduction _chaine;
    private Controleur _controleur;

    public Presenter() {
        _nickname = "";
    }

    public void changeLanguage( Locale locale ) {
        L10n.setLocale(locale);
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

    public void basculerPanne(int index) {
        if (_chaine == null
                || index < 0
                || index >= _chaine.getMachines().size()) {
            return;
        }

        if (_chaine.getMachines().get(index) instanceof AbstractMachine machine) {
            machine.basculerPanne();

            String tempsFormate = formaterTemps(_controleur.getTempsGlobal());

            String etat = L10n.getString(
                    "simulation.status.running",
                    tempsFormate,
                    _chaine.getRobot().getPosition()
            );

            updateView(etat);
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

        updateView(L10n.getString("simulation.status.initialized"));

        _simulationTimer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            _controleur.avancerUnTick();
            String tempsFormate = formaterTemps(_controleur.getTempsGlobal());
            String etat = L10n.getString(
                    "simulation.status.running",
                    tempsFormate,
                    _chaine.getRobot().getPosition()
            );
            updateView(etat);
        }));
        _simulationTimer.setCycleCount(Timeline.INDEFINITE);
        _simulationTimer.play();
    }





    private String formaterTemps( int totalSecondes ) {
        int heures = totalSecondes / 3600;
        int minutes = (totalSecondes % 3600) / 60;
        int secondes = totalSecondes % 60;

        if (heures > 0) {
            return String.format("%dh %02dmin %02ds", heures, minutes, secondes);
        }
        if (minutes > 0) {
            return String.format("%dmin %02ds", minutes, secondes);
        }
        return secondes + "s";

    }
    private void updateView( String status ) {
        List<ImageViewer.MachineState> machines = _chaine.getMachines().stream()
                .map(m -> new ImageViewer.MachineState(
                        m.getType(),
                        m instanceof AbstractMachine am ? am.getNombreDeLots() : 0,
                        m.appelleRobot(),
                        m instanceof AbstractMachine am && am.estEnPanne()
                ))
                .toList();
        List<Integer> stocksBruts = _chaine.getStocksBruts().stream().map(Stock::getTaille).toList();
        List<Integer> stocksFinis = _chaine.getStocksFinis().stream().map(Stock::getTaille).toList();

        _view.updateFactory(machines, stocksBruts, stocksFinis,
                _chaine.getRobot().getPosition(), _chaine.getRobot().getCible(), status);
    }
}