package fr.ensicaen.genielogiciel.project;

import fr.ensicaen.genielogiciel.project.model.MachineM1;
import fr.ensicaen.genielogiciel.project.model.Lot;
import fr.ensicaen.genielogiciel.project.model.StockBrut;
import fr.ensicaen.genielogiciel.project.model.StockFini;
import fr.ensicaen.genielogiciel.project.presenter.Presenter;
import fr.ensicaen.genielogiciel.project.view.L10n;
import fr.ensicaen.genielogiciel.project.view.LoginView;
import javafx.application.Application;
import javafx.stage.Stage;

import java.util.Locale;

public final class Main extends Application {

    private Presenter _presenter;

    @Override
    public void start( final Stage primaryStage ) throws Exception {
        final Locale locale = new Locale.Builder().setLanguage("fr").setRegion("FR").build();
        L10n.setLocale(locale);
        primaryStage.setTitle(L10n.getString("project.title"));
        LoginView view = LoginView.LoginViewFactory.createView(primaryStage);
        MachineM1 m = new MachineM1();
        StockBrut sb = new StockBrut();
        sb.ajouterLot(new Lot(1));
        sb.ajouterLot(new Lot(2));
        StockFini sf = new StockFini();
        _presenter = new Presenter(m, sb, sf);
        _presenter.setLoginView(view);
        view.setPresenter(_presenter);
        view.show();
    }

    @Override
    public void stop() {
        System.out.println(L10n.getString("project.bye", _presenter.getUsername()));
    }
}