module petgame {
    requires javafx.controls;
    requires javafx.fxml;
    requires json.simple;
    requires javafx.media;

    opens petgame to javafx.fxml;
    exports petgame;
}
