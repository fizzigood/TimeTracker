package com.baummann;

// Imports from javafx-library
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.animation.AnimationTimer;

// Imports from java-library
import java.util.ArrayList;

// The Main class that extends the javafx-class Application
// Handles the user interface for registrering members, creating and displaying their individual timers
public class Main extends Application {

    // Collection of all timer-objects
    private ArrayList<MemberTimer> memberTimers = new ArrayList<>();

    // The Main-class version of the javafx start-method
    @Override
    public void start(Stage stage) {

        // Form to create and register a member
        Label title = new Label("Registrera medlem: ");
        // Text fields to take user input
        TextField firstNameField = new TextField();
        // with a text that tells the user what to write.
        firstNameField.setPromptText("Förnamn");

        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Efternamn");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Telefonnummer");

        TextField addressField = new TextField();
        addressField.setPromptText("Adress");

        // Button that saves the member into the system
        Button saveButton = new Button("Spara medlem");

        // Label to show the saved information
        Label saveInfoLabel = new Label();


        // A box that contains all members and their time trackers
        VBox memberBox = new VBox(10);
        memberBox.setPadding(new Insets(10));
        Label memberTitle = new Label("Medlemmar på G: ");
        memberBox.getChildren().add(memberTitle);


        // Logic for the button that saves members, using a lambda-expression
        saveButton.setOnAction(e -> {

            // Collect the values from the text fields and saves as string-values
            String firstName = firstNameField.getText();
            String lastName = lastNameField.getText();
            String phoneNumber = phoneField.getText();
            String homeAddress = addressField.getText();

            // Message to show saved information
            String info = "Sparad: " + firstName + " " + lastName + " | Tel: " + phoneNumber + " | Adress: " + homeAddress;

            // The info message is shown in the label at the bottom of the form
            saveInfoLabel.setText(info);

            // Creates a new timer that belongs to the member (a possible better solution could be to add ID and connect the timer to member ID)
            MemberTimer timer = new MemberTimer(firstName, lastName);
            memberTimers.add(timer);

            // Holds all timers
            memberBox.getChildren().add(timer.getContainer());

            // Clear fields after saving
            firstNameField.clear();
            lastNameField.clear();
            phoneField.clear();
            addressField.clear();
        });


        // A box that holds the main scene/ root-layout, stacking the nodes vertically
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));

        // Adds all elements to the main scene
        root.getChildren().addAll(
                title,
                firstNameField,
                lastNameField,
                phoneField,
                addressField,
                saveButton,
                saveInfoLabel,
                new Label(""),
                memberBox
        );

        // Creates the scene containing the root-box
        Scene scene = new Scene(root, 500, 600);

        // Title shown in the top of the window
        stage.setTitle("Medlemsregister och Tidtagarur");

        // Sets the scene on the stage
        stage.setScene(scene);

        // Aaaaaaand action..!
        stage.show();
    }


    // Class that handles timer logic, formats time and creates individual timer-objects with buttons for each added member
    // Each member has their own container
    public class MemberTimer {

        // The name of the member
        private String firstName;
        private String lastName;

        private long startTime = 0;
        private long elapsedTime = 0; // Makes it possible to start the timer again

        private boolean running = false; // Set to false by default. Running turns true when startButton is clicked

        // Shows the current stopwatch time in the right format
        private Label timeLabel = new Label("00:00:00");

        // AnimationTimer updates ~60 times per second
        private AnimationTimer timer;

        // This is the container holding the member's name, timer display, and buttons
        private VBox container = new VBox(5);

        // Constructor for the timer
        public MemberTimer(String firstName, String lastName) {
            this.firstName = firstName;
            this.lastName = lastName;

            // One button for start, one for stop and one to reset
            Button startButton = new Button("Start");
            Button stopButton = new Button("Stopp");
            Button resetButton = new Button("Nollställ");

            // Keeps the animation updated
            timer = new AnimationTimer() {
                @Override
                public void handle(long now) {
                    if (running) {
                        long nowMillis = System.currentTimeMillis();
                        long total = elapsedTime + (nowMillis - startTime);
                        timeLabel.setText(formatTime(total));
                    }
                }
            };

            // Event handler that keeps track of clicked button, using a lambda-expression "(e -> {})"
            // as long as running equals true the time is updated and shown by animation
            // the start button makes running = true
            startButton.setOnAction(e -> {
                if (!running) {
                    running = true;
                    startTime = System.currentTimeMillis(); // Start time is now
                    timer.start();
                }
            });

            // Stop button is only allowed to do anything if running is true, then makes running = false
            stopButton.setOnAction(e -> {
                if (running) {
                    running = false;
                    elapsedTime += System.currentTimeMillis() - startTime; // How many milliseconds has passed since startTime, added to elapsedTime - holds total time
                    timer.stop();
                }
            });

            // Reset button sets running to false and resets the timer
            resetButton.setOnAction(e -> {
                running = false;
                elapsedTime = 0;
                startTime = 0;
                timeLabel.setText("00:00:00");
                timer.stop();
            });

            // Shows name above timer
            Label nameLabel = new Label(firstName + " " + lastName);

            // Horisontal box for the buttons
            HBox buttonBox = new HBox(10, startButton, stopButton, resetButton);

            // Adds the nodes to a vertical box called "container" using getChildren-method inherited from parent-class in JavaFX-library
            container.getChildren().addAll(
                    nameLabel,
                    timeLabel,
                    buttonBox
            );
        }

        // A box with all info, complete to use in the application
        public VBox getContainer() {
            return container;
        }

        // Formats milliseconds to HH:MM:SS and returns it as a string
        private String formatTime(long ms) {
            long sec = ms / 1000; // 1 second = 1000 milliseconds, calculates number of seconds
            long min = sec / 60; // Number of seconds is divided by 60 to get total minutes
            long hrs = min / 60; // Number of minutes is divided by 60 to get total hours

            sec %= 60; // Remaining seconds after division
            min %= 60; // Remaining minutes after division

            // %d is a placeholder for a whole number, in this case %02d holds the place for two digits, a zero will be added in front if only one digit.
            // adds the value to the variables in following order:
            return String.format("%02d:%02d:%02d", hrs, min, sec);
        }
    }

    // "launch" starts the JavaFX-runtime
    public static void main(String[] args) {
        launch(args);
    }
}
