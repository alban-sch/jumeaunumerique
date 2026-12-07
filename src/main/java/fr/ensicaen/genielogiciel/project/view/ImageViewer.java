package fr.ensicaen.genielogiciel.project.view;

import fr.ensicaen.genielogiciel.project.presenter.Presenter;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class ImageViewer {
    // Dimensions de la scène
    private static final double COLUMN_WIDTH = 100;
    private static final double COLUMN_GAP = 16;
    private static final double MARGIN = 20;
    private static final double STOCK_HEIGHT = 60;
    private static final double SLOT_SIZE = 44;
    private static final double RAW_STOCK_Y = 25;
    private static final double MACHINE_Y = 110;
    private static final double MACHINE_HEIGHT = 80;
    private static final double FINISHED_STOCK_Y = 235;
    private static final double RAIL_Y = 345;
    private static final double ROBOT_WIDTH = 60;
    private static final double ROBOT_HEIGHT = 36;
    private static final Duration ROBOT_MOVE_DURATION = Duration.millis(700);

    // Couleurs
    private static final Color EMPTY_SLOT = Color.web("#f5f5f5");
    private static final Color RAW_LOT = Color.web("#e91e63");
    private static final Color FINISHED_LOT = Color.web("#43a047");
    private static final Color MACHINE_STARVED = Color.web("#ef9a9a");
    private static final Color MACHINE_DONE = Color.web("#ffcc80");
    private static final Color MACHINE_RUNNING = Color.web("#a5d6a7");
    private static final Color TARGET_STROKE = Color.web("#1565c0");
    private static final Color MACHINE_BROKEN = Color.web("#bdbdbd");


    private static Stage _stage;
    @FXML
    private Label titleLabel;
    @FXML
    private Label stockLabel;
    @FXML
    private Label processedLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Pane factoryPane;
    @FXML
    private ImageView imageView;
    private Presenter _presenter;

    private final List<Rectangle> _rawSlots = new ArrayList<>();
    private final List<Label> _rawCounts = new ArrayList<>();
    private final List<Rectangle> _finishedSlots = new ArrayList<>();
    private final List<Label> _finishedCounts = new ArrayList<>();
    private final List<Rectangle> _machineBoxes = new ArrayList<>();
    private final List<Label> _machineInfos = new ArrayList<>();
    private StackPane _robotNode;
    private TranslateTransition _robotMove;
    private boolean _robotPlaced;

    public void show() {
        _stage.show();
    }

    public void setPresenter( Presenter presenter ) {
        _presenter = presenter;
    }

    public void displayImage( Image image ) {
        imageView.setImage(image);
    }

    public void setTitle( String username ) {
        String message = L10n.getString("project.hello", username);
        titleLabel.setText(message);
    }

    public record MachineState( String type, int lots, boolean callsRobot, boolean enPanne ) {
    }

    public void updateFactory( List<MachineState> machines, List<Integer> rawStocks, List<Integer> finishedStocks,
                               int robotPosition, Integer robotTarget, String status) {
        if (_machineBoxes.size() != machines.size()) {
            buildFactory(machines);
        }

        for (int i=0; i < machines.size(); i++) {
            MachineState machine = machines.get(i);
            Rectangle box = _machineBoxes.get(i);
            box.setFill(colorOf(machine));
            boolean isTarget = robotTarget != null && robotTarget == i;
            box.setStroke(isTarget ? TARGET_STROKE : Color.BLACK);
            box.setStrokeWidth(isTarget ? 4 : 1);
            _machineInfos.get(i).setText(L10n.getString("buildFactory.lots") + machine.lots());

            fillSlot(_rawSlots.get(i), _rawCounts.get(i), rawStocks.get(i), RAW_LOT);
            fillSlot(_finishedSlots.get(i), _finishedCounts.get(i), finishedStocks.get(i), FINISHED_LOT);
        }
        moveRobotTo(robotPosition);

        stockLabel.setText(L10n.getString("buildFactory.rawStock") + rawStocks.stream().mapToInt(Integer::intValue).sum());
        processedLabel.setText(L10n.getString("buildFactory.processedStock") + finishedStocks.stream().mapToInt(Integer::intValue).sum());
        statusLabel.setText(status);
    }


    private void buildFactory( List<MachineState> machines ) {
        int count = machines.size();
        factoryPane.getChildren().clear();
        _rawSlots.clear();
        _rawCounts.clear();
        _finishedSlots.clear();
        _finishedCounts.clear();
        _machineBoxes.clear();
        _machineInfos.clear();
        _robotPlaced = false;

        double width = 2 * MARGIN + count * COLUMN_WIDTH + (count - 1) * COLUMN_GAP;
        factoryPane.setPrefWidth(width);
        factoryPane.setMinWidth(width);
        factoryPane.setPrefHeight(RAIL_Y + 50);
        factoryPane.setMinHeight(RAIL_Y + 50);

        Line rail = new Line(MARGIN / 2, RAIL_Y, width - MARGIN / 2, RAIL_Y);
        rail.setStroke(Color.DIMGRAY);
        rail.setStrokeWidth(3);
        rail.getStyleClass().add("rail");
        factoryPane.getChildren().add(rail);

        for (int i = 0; i < count; i++) {
            double x = columnX(i);
            addStock(x, RAW_STOCK_Y, L10n.getString("buildFactory.rawStock"), Color.web("#ffd6f0"), _rawSlots, _rawCounts);
            addMachine(i, x, machines.get(i));
            addStock(x, FINISHED_STOCK_Y, L10n.getString("buildFactory.processedStock"), Color.web("#d7f0d9"), _finishedSlots, _finishedCounts);
            addLabel("P" + i, x, RAIL_Y + 8, "caption");
        }

        _robotNode = createRobot();
        factoryPane.getChildren().add(_robotNode);

        if (_stage != null) {
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            double targetWidth = Math.min(width + 40, screenBounds.getWidth() * 0.95);
            _stage.setWidth(Math.max(850, targetWidth));
            _stage.setHeight(Math.min(720, screenBounds.getHeight() * 0.92));
            _stage.centerOnScreen();
        }
    }

    private void addStock( double x, double y, String caption, Color background,
                           List<Rectangle> slots, List<Label> counts ) {
        addLabel(caption, x, y - 22, "caption");

        Rectangle box = new Rectangle(x, y, COLUMN_WIDTH, STOCK_HEIGHT);
        box.setArcWidth(12);
        box.setArcHeight(12);
        box.setFill(background);
        box.setStroke(Color.BLACK);
        factoryPane.getChildren().add(box);

        // Un seul emplacement par stock : il affiche le nombre de lots présents
        Rectangle slot = new Rectangle(x + (COLUMN_WIDTH - SLOT_SIZE) / 2, y + (STOCK_HEIGHT - SLOT_SIZE) / 2,
                SLOT_SIZE, SLOT_SIZE);
        slot.setArcWidth(6);
        slot.setArcHeight(6);
        slot.setFill(EMPTY_SLOT);
        slot.setStroke(Color.GRAY);
        factoryPane.getChildren().add(slot);
        slots.add(slot);

        Label count = new Label("0");
        count.getStyleClass().add("stock-count");
        count.setPrefSize(SLOT_SIZE, SLOT_SIZE);
        count.setAlignment(Pos.CENTER);
        count.setLayoutX(slot.getX());
        count.setLayoutY(slot.getY());
        factoryPane.getChildren().add(count);
        counts.add(count);
    }

    private void addMachine(int index, double x, MachineState state ) {
        Rectangle box = new Rectangle(x, MACHINE_Y, COLUMN_WIDTH, MACHINE_HEIGHT);
        box.setArcWidth(6);
        box.setArcHeight(6);
        box.setFill(MACHINE_STARVED);
        box.setStroke(Color.BLACK);
        factoryPane.getChildren().add(box);
        _machineBoxes.add(box);

        box.setOnMouseClicked(event -> {
            if (_presenter != null) {
                _presenter.basculerPanne(index);
            }
        });
        box.setStyle("-fx-cursor: hand;");


        Label type = addLabel(state.type(), x, MACHINE_Y + 12, "machine-title");
        type.setMouseTransparent(true);
        type.setPrefWidth(COLUMN_WIDTH);
        type.setAlignment(Pos.CENTER);

        Label info = addLabel("", x, MACHINE_Y + 48, "machine-info");
        info.setMouseTransparent(true);
        info.setPrefWidth(COLUMN_WIDTH);
        info.setAlignment(Pos.CENTER);
        _machineInfos.add(info);
    }

    private Label addLabel( String text, double x, double y, String styleClass ) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        label.setLayoutX(x);
        label.setLayoutY(y);
        factoryPane.getChildren().add(label);
        return label;
    }

    private StackPane createRobot() {
        Rectangle body = new Rectangle(ROBOT_WIDTH, ROBOT_HEIGHT);
        body.setArcWidth(12);
        body.setArcHeight(12);
        body.setFill(Color.web("#2962ff"));
        body.setStroke(Color.BLACK);

        Label text = new Label(L10n.getString("buildFactory.robot"));
        text.getStyleClass().add("robot-label");

        StackPane robot = new StackPane(body, text);
        robot.setLayoutY(RAIL_Y - ROBOT_HEIGHT - 4);
        return robot;
    }

    private void moveRobotTo( int position ) {
        double targetX = columnX(position) + (COLUMN_WIDTH - ROBOT_WIDTH) / 2;
        if (!_robotPlaced) {
            _robotNode.setTranslateX(targetX);
            _robotPlaced = true;
            return;
        }
        if (_robotMove != null) {
            _robotMove.stop();
        }
        _robotMove = new TranslateTransition(ROBOT_MOVE_DURATION, _robotNode);
        _robotMove.setToX(targetX);
        _robotMove.play();
    }

    private static void fillSlot( Rectangle slot, Label count, int lots, Color lotColor ) {
        slot.setFill(lots > 0 ? lotColor : EMPTY_SLOT);
        count.setText(String.valueOf(lots));
    }

    private static Color colorOf( MachineState machine ) {
        if (machine.enPanne()) {
            return MACHINE_BROKEN;
        }

        if (machine.lots() == 0) {
            return MACHINE_STARVED;
        }
        return machine.callsRobot() ? MACHINE_DONE : MACHINE_RUNNING;
    }

    private static double columnX( int index ) {
        return MARGIN + index * (COLUMN_WIDTH + COLUMN_GAP);
    }

    @FXML
    private void onDisplayImage() {
        _presenter.displayImage();
    }

    @FXML
    private void exitApplication() {
        _presenter.exitApplication();
    }

    public static final class ImageViewerFactory {
        private ImageViewerFactory() {
            // Factory class as Utility class where the constructor is private
        }

        public static ImageViewer createView() throws IOException {
            final FXMLLoader loader = new FXMLLoader(LoginView.class.getResource("ImageViewer.fxml"), L10n.getMessageBundle());
            final Parent root = loader.load();
            final ImageViewer view = loader.getController();
            final Scene scene = new Scene(root, 800, 600);
            final Stage stage = new Stage();
            stage.setTitle(L10n.getString("project.title"));
            stage.setScene(scene);
            _stage = stage;
            return view;
        }

    }
}